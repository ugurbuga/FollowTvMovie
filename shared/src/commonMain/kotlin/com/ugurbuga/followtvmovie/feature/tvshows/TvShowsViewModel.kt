package com.ugurbuga.followtvmovie.feature.tvshows

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaItems
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class TvShowsUiState(
    val selectedStatus: WatchStatus = WatchStatus.WATCH_LATER,
    val items: List<SavedMediaItem> = emptyList(),
)

class TvShowsViewModel(
    getSavedMediaItems: GetSavedMediaItems,
) : ViewModel() {

    private val _selectedStatus = MutableStateFlow(WatchStatus.WATCH_LATER)

    val uiState: StateFlow<TvShowsUiState> = combine(
        _selectedStatus,
        getSavedMediaItems.all(),
    ) { status, allSaved ->
        val filtered = allSaved.filter { it.mediaType == MediaType.TV_SHOW && it.status == status }
        TvShowsUiState(selectedStatus = status, items = filtered)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TvShowsUiState(),
    )

    fun selectStatus(status: WatchStatus) {
        _selectedStatus.update { status }
    }
}
