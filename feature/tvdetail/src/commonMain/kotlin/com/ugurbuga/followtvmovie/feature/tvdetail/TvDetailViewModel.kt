package com.ugurbuga.followtvmovie.feature.tvdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.common.isFutureDate
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaStatus
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.RemoveSavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SaveMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.tv.GetTvShowDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TvDetailViewModel(
    private val tvId: Int,
    private val getTvShowDetail: GetTvShowDetail,
    private val getSavedMediaStatus: GetSavedMediaStatus,
    private val saveMediaItem: SaveMediaItem,
    private val removeSavedMediaItem: RemoveSavedMediaItem,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TvDetailUiState(isLoading = true))
    val uiState: StateFlow<TvDetailUiState> = _uiState

    init {
        loadDetail()
        checkSavedStatus()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val detail = getTvShowDetail(tvId)
                _uiState.update { it.copy(isLoading = false, tvShow = detail) }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Detaylar yüklenemedi.",
                    )
                }
            }
        }
    }

    private fun checkSavedStatus() {
        viewModelScope.launch {
            val savedItem = getSavedMediaStatus(tvId, MediaType.TV_SHOW)
            _uiState.update { it.copy(savedStatus = savedItem?.status) }
        }
    }

    fun onSaveButtonClick(): Boolean {
        val tvShow = _uiState.value.tvShow ?: return false
        if (isFutureDate(tvShow.firstAirDate)) {
            if (_uiState.value.savedStatus != null) {
                removeFromSaved()
            } else {
                setWatchStatus(WatchStatus.WATCH_LATER, isAuto = true)
            }
            return false
        } else {
            return true
        }
    }

    fun setWatchStatus(status: WatchStatus, isAuto: Boolean = false) {
        val tvShow = _uiState.value.tvShow ?: return
        viewModelScope.launch {
            val savedItem = SavedMediaItem(
                id = tvShow.id,
                mediaType = MediaType.TV_SHOW,
                status = status,
                title = tvShow.name,
                posterPath = tvShow.posterPath,
                releaseDate = tvShow.firstAirDate,
                voteAverage = tvShow.voteAverage,
                nextEpisodeAirDate = tvShow.nextEpisodeAirDate,
            )
            saveMediaItem(savedItem)
            _uiState.update {
                it.copy(
                    savedStatus = status,
                    userMessage = if (isAuto) "Henüz yayınlanmadığı için İzleyeceklerim listesine eklendi." else null,
                )
            }
        }
    }

    fun removeFromSaved() {
        viewModelScope.launch {
            removeSavedMediaItem(tvId, MediaType.TV_SHOW)
            _uiState.update { it.copy(savedStatus = null) }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
