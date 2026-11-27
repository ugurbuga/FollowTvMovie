package com.ugurbuga.followtvmovie.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.movie.GetPopularMovies
import com.ugurbuga.followtvmovie.core.domain.movie.GetUpcomingMovies
import com.ugurbuga.followtvmovie.core.domain.tv.GetPopularTvShows
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class DiscoverViewModel(
    private val getPopularMovies: GetPopularMovies,
    private val getUpcomingMovies: GetUpcomingMovies,
    private val getPopularTvShows: GetPopularTvShows,
    private val closeNetwork: () -> Unit = {},
) : ViewModel() {
    private val _uiState = kotlinx.coroutines.flow.MutableStateFlow(DiscoverUiState())
    val uiState: kotlinx.coroutines.flow.StateFlow<DiscoverUiState> = _uiState

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                moviesPage = 1,
                upcomingPage = 1,
                tvPage = 1,
            )
            try {
                val movies = getPopularMovies(1)
                val upcoming = getUpcomingMovies(1)
                val tv = getPopularTvShows(1)
                _uiState.value = DiscoverUiState(
                    isLoading = false,
                    movies = movies.distinctBy { it.id },
                    moviesPage = 1,
                    upcomingMovies = upcoming.distinctBy { it.id },
                    upcomingPage = 1,
                    tvShows = tv.distinctBy { it.id },
                    tvPage = 1,
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "İçerikler yüklenemedi.",
                )
            }
        }
    }

    fun loadMoreMovies() {
        val state = _uiState.value
        if (state.isLoadingMoreMovies || state.isLoading) return
        viewModelScope.launch {
            _uiState.value = state.copy(isLoadingMoreMovies = true)
            try {
                val nextPage = state.moviesPage + 1
                val moreMovies = getPopularMovies(nextPage)
                _uiState.value = _uiState.value.copy(
                    movies = (_uiState.value.movies + moreMovies).distinctBy { it.id },
                    moviesPage = nextPage,
                    isLoadingMoreMovies = false,
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoadingMoreMovies = false)
            }
        }
    }

    fun loadMoreUpcoming() {
        val state = _uiState.value
        if (state.isLoadingMoreUpcoming || state.isLoading) return
        viewModelScope.launch {
            _uiState.value = state.copy(isLoadingMoreUpcoming = true)
            try {
                val nextPage = state.upcomingPage + 1
                val moreUpcoming = getUpcomingMovies(nextPage)
                _uiState.value = _uiState.value.copy(
                    upcomingMovies = (_uiState.value.upcomingMovies + moreUpcoming).distinctBy { it.id },
                    upcomingPage = nextPage,
                    isLoadingMoreUpcoming = false,
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoadingMoreUpcoming = false)
            }
        }
    }

    fun loadMoreTvShows() {
        val state = _uiState.value
        if (state.isLoadingMoreTv || state.isLoading) return
        viewModelScope.launch {
            _uiState.value = state.copy(isLoadingMoreTv = true)
            try {
                val nextPage = state.tvPage + 1
                val moreTv = getPopularTvShows(nextPage)
                _uiState.value = _uiState.value.copy(
                    tvShows = (_uiState.value.tvShows + moreTv).distinctBy { it.id },
                    tvPage = nextPage,
                    isLoadingMoreTv = false,
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoadingMoreTv = false)
            }
        }
    }

    override fun onCleared() {
        closeNetwork()
    }
}
