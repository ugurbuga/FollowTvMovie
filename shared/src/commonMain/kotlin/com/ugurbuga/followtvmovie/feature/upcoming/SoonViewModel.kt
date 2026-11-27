package com.ugurbuga.followtvmovie.feature.upcoming

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.data.sync.TvShowSyncManager
import com.ugurbuga.followtvmovie.core.domain.common.isFutureDate
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaItems
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SoonTab {
    MOVIES,
    TV_SHOWS,
}

data class SoonUiState(
    val selectedTab: SoonTab = SoonTab.MOVIES,
    val movieItems: List<SavedMediaItem> = emptyList(),
    val tvShowItems: List<SavedMediaItem> = emptyList(),
    val isLoading: Boolean = true,
)

class SoonViewModel(
    private val getSavedMediaItems: GetSavedMediaItems,
    private val tvShowSyncManager: TvShowSyncManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SoonUiState())
    val uiState: StateFlow<SoonUiState> = _uiState.asStateFlow()

    init {
        observeSavedItems()
        syncTvShows()
    }

    fun selectTab(tab: SoonTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    private fun observeSavedItems() {
        viewModelScope.launch {
            getSavedMediaItems.all().collect { items ->
                val upcomingMovies = items.filter { item ->
                    item.mediaType == MediaType.MOVIE &&
                        item.status == WatchStatus.WATCH_LATER &&
                        isFutureDate(item.releaseDate)
                }.sortedBy { it.releaseDate }

                val upcomingTvShows = items.filter { item ->
                    item.mediaType == MediaType.TV_SHOW &&
                        isFutureDate(item.nextEpisodeAirDate ?: item.releaseDate)
                }.sortedBy { it.nextEpisodeAirDate ?: it.releaseDate }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        movieItems = upcomingMovies,
                        tvShowItems = upcomingTvShows,
                    )
                }
            }
        }
    }

    fun refresh() {
        syncTvShows()
    }

    private fun syncTvShows() {
        viewModelScope.launch {
            tvShowSyncManager.syncSavedTvShows()
        }
    }
}
