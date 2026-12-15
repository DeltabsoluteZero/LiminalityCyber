package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.VulnerabilityRepository
import com.example.domain.model.PatchStatus
import com.example.domain.model.VulnerabilitySummary
import com.example.domain.system.KernelScanReport
import com.example.domain.system.KernelScanner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "CheckViewModel"

enum class CheckListFilter(val label: String) {
    ALL("All"),
    ROOT_ACCESS("Root Access"),
    PATCHED("Patched"),
    NEEDS_ACTION("Needs Action"),
    RANSOMWARE("Ransomware")
}

sealed interface CheckUiState {
    data object Idle : CheckUiState
    data class Loading(
        val phaseLabel: String,
        val statusMessage: String,
        val kernelReport: KernelScanReport? = null
    ) : CheckUiState
    data class Success(
        val kernelReport: KernelScanReport,
        val allItems: List<VulnerabilitySummary>,
        val filteredItems: List<VulnerabilitySummary>,
        val selectedFilter: CheckListFilter = CheckListFilter.ALL,
        val headerTitle: String,
        val subtitle: String? = null,
        val resolvedCodename: String? = null,
        val aiNote: String? = null,
        val checkedPackage: String? = null,
        val checkedEcosystem: String? = null,
        val checkedVersion: String? = null
    ) : CheckUiState
    data class Error(
        val message: String,
        val kernelReport: KernelScanReport? = null
    ) : CheckUiState
}

class CheckViewModel(
    private val repository: VulnerabilityRepository,
    private val kernelScanner: KernelScanner = KernelScanner()
) : ViewModel() {

    val supportedEcosystems = listOf(
        "npm",
        "PyPI",
        "Maven",
        "Go",
        "crates.io",
        "NuGet",
        "Debian",
        "Android"
    )

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _isPackageMode = MutableStateFlow(false)
    val isPackageMode: StateFlow<Boolean> = _isPackageMode.asStateFlow()

    private val _selectedEcosystem = MutableStateFlow("Maven")
    val selectedEcosystem: StateFlow<String> = _selectedEcosystem.asStateFlow()

    private val _packageName = MutableStateFlow("")
    val packageName: StateFlow<String> = _packageName.asStateFlow()

    private val _packageVersion = MutableStateFlow("")
    val packageVersion: StateFlow<String> = _packageVersion.asStateFlow()

    private val _uiState = MutableStateFlow<CheckUiState>(CheckUiState.Idle)
    val uiState: StateFlow<CheckUiState> = _uiState.asStateFlow()

    fun updateQuery(value: String) {
        _query.value = value
    }

    fun togglePackageMode() {
        _isPackageMode.value = !_isPackageMode.value
    }

    fun selectEcosystem(ecosystem: String) {
        _selectedEcosystem.value = ecosystem
    }

    fun updatePackageName(value: String) {
        _packageName.value = value
    }

    fun updatePackageVersion(value: String) {
        _packageVersion.value = value
    }

    fun selectFilter(filter: CheckListFilter) {
        val current = _uiState.value as? CheckUiState.Success ?: return
        _uiState.value = current.copy(
            selectedFilter = filter,
            filteredItems = applyFilter(current.allItems, filter)
        )
    }

    /**
     * Kernel-first one-tap vulnerability check:
     * 1. Scans the device Linux kernel, architecture, and Android security patch level first.
     * 2. Uses the kernel report to check kernel + active vulnerabilities, or runs the requested query/package check.
     */
    fun runOneTapCheck(overrideQuery: String? = null) {
        if (overrideQuery != null) {
            _isPackageMode.value = false
            _query.value = overrideQuery
        }

        if (_isPackageMode.value) {
            val pkg = _packageName.value.trim()
            if (pkg.isBlank()) {
                _uiState.value = CheckUiState.Error("Enter a package name (e.g. log4j-core, lodash, urllib3).")
                return
            }
        }

        viewModelScope.launch {
            var scannedKernel: KernelScanReport? = null
            try {
                // Step 1: Scan the kernel first
                _uiState.value = CheckUiState.Loading(
                    phaseLabel = "PHASE 1 · SCANNING KERNEL",
                    statusMessage = "Reading Linux kernel release, CPU architecture & security patch level…"
                )
                val kernelReport = kernelScanner.scanKernel()
                scannedKernel = kernelReport
                // Brief visual pause so the user clearly observes kernel scan completion before feed check
                delay(350L)

                // Step 2: Check vulnerabilities based on mode / query
                if (_isPackageMode.value) {
                    val pkg = _packageName.value.trim()
                    val ecosystem = _selectedEcosystem.value
                    val version = _packageVersion.value.trim().takeIf { it.isNotBlank() }
                    val label = if (version != null) "$ecosystem/$pkg@$version" else "$ecosystem/$pkg"

                    _uiState.value = CheckUiState.Loading(
                        phaseLabel = "PHASE 2 · CHECKING PACKAGE",
                        statusMessage = "Kernel ${kernelReport.baseKernelVersion} scanned — querying OSV.dev for $label…",
                        kernelReport = kernelReport
                    )

                    val results = repository.checkPackageVulnerabilities(ecosystem, pkg, version)
                    _uiState.value = CheckUiState.Success(
                        kernelReport = kernelReport,
                        allItems = results,
                        filteredItems = results,
                        headerTitle = if (results.isEmpty()) "No Vulnerabilities Found" else "${results.size} Vulnerability(ies) for $label",
                        subtitle = label,
                        checkedPackage = pkg,
                        checkedEcosystem = ecosystem,
                        checkedVersion = version
                    )
                } else {
                    val trimmed = _query.value.trim()
                    if (trimmed.isEmpty()) {
                        _uiState.value = CheckUiState.Loading(
                            phaseLabel = "PHASE 2 · CHECKING VULNERABILITIES",
                            statusMessage = "Kernel ${kernelReport.baseKernelVersion} (${kernelReport.architecture}) scanned — checking kernel & live CVEs…",
                            kernelReport = kernelReport
                        )

                        val results = repository.checkKernelVulnerabilities(kernelReport)
                        if (results.isEmpty()) {
                            _uiState.value = CheckUiState.Error(
                                message = "No live vulnerability feeds could be reached. Check network and retry.",
                                kernelReport = kernelReport
                            )
                        } else {
                            _uiState.value = CheckUiState.Success(
                                kernelReport = kernelReport,
                                allItems = results,
                                filteredItems = results,
                                headerTitle = "Kernel ${kernelReport.majorMinor} & Live Vulnerabilities",
                                subtitle = "${results.size} vulnerabilities checked against kernel ${kernelReport.baseKernelVersion} & CISA KEV"
                            )
                        }
                    } else {
                        _uiState.value = CheckUiState.Loading(
                            phaseLabel = "PHASE 2 · CHECKING VULNERABILITIES",
                            statusMessage = "Kernel ${kernelReport.baseKernelVersion} scanned — checking \"$trimmed\" across NVD, OSV & CISA KEV…",
                            kernelReport = kernelReport
                        )

                        val outcome = repository.searchVulnerabilities(trimmed)
                        if (outcome.results.isEmpty()) {
                            _uiState.value = CheckUiState.Error(
                                message = "No vulnerability records matched \"$trimmed\". Try a CVE ID (e.g. CVE-2021-44228) or product name.",
                                kernelReport = kernelReport
                            )
                        } else {
                            _uiState.value = CheckUiState.Success(
                                kernelReport = kernelReport,
                                allItems = outcome.results,
                                filteredItems = outcome.results,
                                headerTitle = "${outcome.results.size} Result(s) for \"$trimmed\"",
                                resolvedCodename = outcome.resolvedCodename,
                                aiNote = outcome.aiResolutionNote
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Kernel-first vulnerability check failed", e)
                _uiState.value = CheckUiState.Error(
                    message = e.localizedMessage ?: "Vulnerability check failed. Check network and retry.",
                    kernelReport = scannedKernel
                )
            }
        }
    }

    private fun applyFilter(
        items: List<VulnerabilitySummary>,
        filter: CheckListFilter
    ): List<VulnerabilitySummary> {
        return when (filter) {
            CheckListFilter.ALL -> items
            CheckListFilter.ROOT_ACCESS -> items.filter { it.canGrantRoot }
            CheckListFilter.PATCHED -> items.filter { it.patchStatus == PatchStatus.PATCHED }
            CheckListFilter.NEEDS_ACTION -> items.filter { it.patchStatus != PatchStatus.PATCHED }
            CheckListFilter.RANSOMWARE -> items.filter {
                it.ransomwareUse.equals("Known", ignoreCase = true)
            }
        }
    }
}
