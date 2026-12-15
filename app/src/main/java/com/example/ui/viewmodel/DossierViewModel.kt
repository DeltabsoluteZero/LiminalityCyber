package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.VulnerabilityRepository
import com.example.domain.model.AnalystMessage
import com.example.domain.model.VulnerabilityDossier
import com.example.domain.util.RootAccessAssessment
import com.example.domain.util.RootAccessAnalyzer
import com.example.domain.util.VersionCheckResult
import com.example.domain.util.VersionMatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "DossierViewModel"

sealed interface DossierUiState {
    data object Loading : DossierUiState
    data class Ready(
        val dossier: VulnerabilityDossier,
        val isAiLoading: Boolean = false,
        val versionCheckInput: String = "",
        val versionCheckResult: VersionCheckResult? = null,
        val analystMessages: List<AnalystMessage> = emptyList(),
        val isAnalystReplying: Boolean = false,
        val analystError: String? = null
    ) : DossierUiState
    data class Error(val message: String) : DossierUiState
}

class DossierViewModel(
    private val vulnId: String,
    private val sourcePackage: String?,
    private val sourceEcosystem: String?,
    private val checkedVersion: String?,
    private val repository: VulnerabilityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DossierUiState>(DossierUiState.Loading)
    val uiState: StateFlow<DossierUiState> = _uiState.asStateFlow()

    val isWatchlisted: StateFlow<Boolean> = repository.observeIsWatchlisted(vulnId.trim().uppercase())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private var currentNote: String = ""

    init {
        viewModelScope.launch {
            repository.observeWatchlistItem(vulnId.trim().uppercase()).collect { entity ->
                if (entity != null) {
                    currentNote = entity.userNote
                }
            }
        }
        loadDossier()
    }

    fun loadDossier() {
        viewModelScope.launch {
            _uiState.value = DossierUiState.Loading
            try {
                val dossier = repository.fetchDossier(
                    id = vulnId,
                    sourcePackage = sourcePackage,
                    sourceEcosystem = sourceEcosystem,
                    checkedVersion = checkedVersion
                )

                val initialVersion = checkedVersion.orEmpty()
                val initialVersionCheck = if (initialVersion.isNotBlank()) {
                    VersionMatcher.checkVersion(initialVersion, dossier.affectedRanges, dossier.patchedVersions)
                } else {
                    null
                }

                _uiState.value = DossierUiState.Ready(
                    dossier = dossier,
                    isAiLoading = true,
                    versionCheckInput = initialVersion,
                    versionCheckResult = initialVersionCheck
                )

                synthesizeAiBriefInternal(dossier)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load dossier for $vulnId", e)
                _uiState.value = DossierUiState.Error(
                    e.localizedMessage ?: "Unable to fetch live dossier for $vulnId."
                )
            }
        }
    }

    fun retryAiSynthesis() {
        val current = _uiState.value as? DossierUiState.Ready ?: return
        viewModelScope.launch {
            _uiState.value = current.copy(
                isAiLoading = true,
                dossier = current.dossier.copy(aiError = null)
            )
            synthesizeAiBriefInternal(current.dossier)
        }
    }

    private suspend fun synthesizeAiBriefInternal(baseDossier: VulnerabilityDossier) {
        try {
            val brief = repository.synthesizeAiBrief(baseDossier)
            val current = _uiState.value as? DossierUiState.Ready ?: return
            val mergedPatched = (brief.patchedVersions + current.dossier.patchedVersions).distinct()
            val mergedRoot = RootAccessAnalyzer.mergeWithAi(
                heuristic = RootAccessAssessment(
                    canGrantRoot = current.dossier.canGrantRoot,
                    risk = current.dossier.rootAccessRisk,
                    reason = current.dossier.rootAccessReason
                ),
                aiCanGrantRoot = brief.canGrantRootAccess,
                aiReason = brief.rootAccessReason
            )
            val updatedDossier = current.dossier.copy(
                codename = brief.codename.ifBlank { current.dossier.codename },
                patchStatus = if (brief.patchStatus.name != "UNKNOWN") brief.patchStatus else current.dossier.patchStatus,
                patchedVersions = mergedPatched,
                aiBrief = brief,
                aiError = null,
                canGrantRoot = mergedRoot.canGrantRoot,
                rootAccessRisk = mergedRoot.risk,
                rootAccessReason = mergedRoot.reason
            )
            val refreshedVersionCheck = if (current.versionCheckInput.isNotBlank()) {
                VersionMatcher.checkVersion(
                    current.versionCheckInput,
                    updatedDossier.affectedRanges,
                    updatedDossier.patchedVersions
                )
            } else {
                current.versionCheckResult
            }
            _uiState.value = current.copy(
                dossier = updatedDossier,
                isAiLoading = false,
                versionCheckResult = refreshedVersionCheck
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val detail = repository.describeAiError(e)
            Log.e(TAG, "AI threat brief synthesis failed for ${baseDossier.id}: $detail", e)
            val current = _uiState.value as? DossierUiState.Ready ?: return
            _uiState.value = current.copy(
                isAiLoading = false,
                dossier = current.dossier.copy(aiError = detail)
            )
        }
    }

    fun updateVersionCheckInput(value: String) {
        val current = _uiState.value as? DossierUiState.Ready ?: return
        _uiState.value = current.copy(versionCheckInput = value)
    }

    fun verifyInstalledVersion() {
        val current = _uiState.value as? DossierUiState.Ready ?: return
        val result = VersionMatcher.checkVersion(
            installedVersion = current.versionCheckInput,
            affectedRanges = current.dossier.affectedRanges,
            patchedVersions = current.dossier.patchedVersions
        )
        _uiState.value = current.copy(versionCheckResult = result)
    }

    fun toggleWatchlist() {
        val current = _uiState.value as? DossierUiState.Ready ?: return
        viewModelScope.launch {
            if (isWatchlisted.value) {
                repository.removeFromWatchlist(current.dossier.id)
            } else {
                repository.saveToWatchlist(current.dossier, existingNote = currentNote)
            }
        }
    }

    fun askAnalyst(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return
        val current = _uiState.value as? DossierUiState.Ready ?: return
        if (current.isAnalystReplying) return

        viewModelScope.launch {
            val updatedHistory = current.analystMessages + AnalystMessage(isUser = true, text = trimmed)
            _uiState.value = current.copy(
                analystMessages = updatedHistory,
                isAnalystReplying = true,
                analystError = null
            )

            try {
                val replyBuffer = StringBuilder()
                repository.askAnalystStream(
                    dossier = current.dossier,
                    history = current.analystMessages,
                    question = trimmed
                ).collect { fullText ->
                    replyBuffer.append(fullText)
                }

                val latest = _uiState.value as? DossierUiState.Ready ?: return@launch
                val reply = replyBuffer.toString().trim()
                if (reply.isNotBlank()) {
                    _uiState.value = latest.copy(
                        analystMessages = latest.analystMessages + AnalystMessage(isUser = false, text = reply),
                        isAnalystReplying = false
                    )
                } else {
                    _uiState.value = latest.copy(
                        isAnalystReplying = false,
                        analystError = "Analyst returned an empty response."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = repository.describeAiError(e)
                Log.e(TAG, "Analyst Q&A failed: $detail", e)
                val latest = _uiState.value as? DossierUiState.Ready ?: return@launch
                _uiState.value = latest.copy(
                    isAnalystReplying = false,
                    analystError = detail
                )
            }
        }
    }
}
