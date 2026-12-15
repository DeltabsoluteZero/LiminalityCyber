package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WatchlistItemEntity
import com.example.data.repository.VulnerabilityRepository
import com.example.domain.model.PatchStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "WatchlistViewModel"

enum class WatchlistFilter(val label: String) {
    ALL("All"),
    ROOT_ACCESS("Root Access"),
    UNPATCHED("Unpatched / Action"),
    PATCHED("Patched"),
    EXPLOITED("Exploited")
}

data class WatchlistUiState(
    val items: List<WatchlistItemEntity> = emptyList(),
    val selectedFilter: WatchlistFilter = WatchlistFilter.ALL,
    val isRefreshing: Boolean = false,
    val statusBanner: String? = null
)

class WatchlistViewModel(
    private val repository: VulnerabilityRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(WatchlistFilter.ALL)
    private val _isRefreshing = MutableStateFlow(false)
    private val _statusBanner = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WatchlistUiState> = combine(
        repository.observeWatchlist(),
        _selectedFilter,
        _isRefreshing,
        _statusBanner
    ) { items, filter, refreshing, banner ->
        val filtered = when (filter) {
            WatchlistFilter.ALL -> items
            WatchlistFilter.ROOT_ACCESS -> items.filter { it.canGrantRoot }
            WatchlistFilter.UNPATCHED -> items.filter {
                it.patchStatus == PatchStatus.UNPATCHED_ZERO_DAY.name ||
                    it.patchStatus == PatchStatus.PARTIAL_OR_WORKAROUND.name ||
                    it.patchStatus == PatchStatus.END_OF_LIFE.name ||
                    it.patchStatus == PatchStatus.UNKNOWN.name
            }
            WatchlistFilter.PATCHED -> items.filter { it.patchStatus == PatchStatus.PATCHED.name }
            WatchlistFilter.EXPLOITED -> items.filter { it.isActivelyExploited }
        }
        WatchlistUiState(
            items = filtered,
            selectedFilter = filter,
            isRefreshing = refreshing,
            statusBanner = banner
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WatchlistUiState())

    fun selectFilter(filter: WatchlistFilter) {
        _selectedFilter.value = filter
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun updateNote(id: String, note: String) {
        viewModelScope.launch {
            repository.updateWatchlistNote(id, note)
            _statusBanner.value = "Saved local note for $id"
        }
    }

    fun remove(id: String) {
        viewModelScope.launch {
            repository.removeFromWatchlist(id)
        }
    }

    fun refreshAll() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _statusBanner.value = null
            try {
                val count = repository.refreshAllWatchlist()
                _statusBanner.value = "Re-checked $count tracked items against live feeds."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to refresh watchlist", e)
                _statusBanner.value = e.localizedMessage ?: "Failed to refresh watchlist."
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
