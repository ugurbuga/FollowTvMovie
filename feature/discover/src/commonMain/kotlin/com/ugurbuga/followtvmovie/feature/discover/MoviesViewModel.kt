package com.ugurbuga.followtvmovie.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaItems
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MoviesUiState(
    val selectedTab: WatchStatus = WatchStatus.WATCH_LATER,
    val watchLaterItems: List<SavedMediaItem> = emptyList(),
    val watchedItems: List<SavedMediaItem> = emptyList(),
)

class MoviesViewModel(
    private val getSavedMediaItems: GetSavedMediaItems,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    init {
        observeItems()
    }

    private fun observeItems() {
        viewModelScope.launch {
            getSavedMediaItems(MediaType.MOVIE, WatchStatus.WATCH_LATER).collect { items ->
                _uiState.update { it.copy(watchLaterItems = items) }
            }
        }
        viewModelScope.launch {
            getSavedMediaItems(MediaType.MOVIE, WatchStatus.WATCHED).collect { items ->
                _uiState.update { it.copy(watchedItems = items) }
            }
        }
    }

    fun selectTab(status: WatchStatus) {
        _uiState.update { it.copy(selectedTab = status) }
    }
}
