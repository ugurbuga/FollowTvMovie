package com.ugurbuga.followtvmovie.feature.moviedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.common.isFutureDate
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaStatus
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.RemoveSavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SaveMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.movie.GetMovieDetail
import com.ugurbuga.followtvmovie.core.domain.movie.MovieDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch



class MovieDetailViewModel(
    private val movieId: Int,
    private val getMovieDetail: GetMovieDetail,
    private val getSavedMediaStatus: GetSavedMediaStatus,
    private val saveMediaItem: SaveMediaItem,
    private val removeSavedMediaItem: RemoveSavedMediaItem,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MovieDetailUiState(isLoading = true))
    val uiState: StateFlow<MovieDetailUiState> = _uiState

    init {
        loadDetail()
        checkSavedStatus()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val detail = getMovieDetail(movieId)
                _uiState.update { it.copy(isLoading = false, movie = detail) }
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
            val savedItem = getSavedMediaStatus(movieId, MediaType.MOVIE)
            _uiState.update { it.copy(savedStatus = savedItem?.status) }
        }
    }

    fun onSaveButtonClick(): Boolean {
        val movie = _uiState.value.movie ?: return false
        if (isFutureDate(movie.releaseDate)) {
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
        val movie = _uiState.value.movie ?: return
        viewModelScope.launch {
            val savedItem = SavedMediaItem(
                id = movie.id,
                mediaType = MediaType.MOVIE,
                status = status,
                title = movie.title,
                posterPath = movie.posterPath,
                releaseDate = movie.releaseDate,
                voteAverage = movie.voteAverage,
            )
            saveMediaItem(savedItem)
            _uiState.update {
                it.copy(
                    savedStatus = status,
                    userMessage = if (isAuto) "Henüz vizyona girmediği için İzleyeceklerim listesine eklendi." else null,
                )
            }
        }
    }

    fun removeFromSaved() {
        viewModelScope.launch {
            removeSavedMediaItem(movieId, MediaType.MOVIE)
            _uiState.update { it.copy(savedStatus = null) }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
