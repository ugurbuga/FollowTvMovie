package com.ugurbuga.followtvmovie.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.movie.GetUpcomingMovies
import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UpcomingUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val page: Int = 1,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
)

class UpcomingViewModel(
    private val getUpcomingMovies: GetUpcomingMovies,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpcomingUiState())
    val uiState: StateFlow<UpcomingUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, page = 1) }
            try {
                val upcoming = getUpcomingMovies(1)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        movies = upcoming.distinctBy { movie -> movie.id },
                        page = 1,
                    )
                }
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

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            try {
                val nextPage = state.page + 1
                val moreUpcoming = getUpcomingMovies(nextPage)
                _uiState.update {
                    it.copy(
                        movies = (it.movies + moreUpcoming).distinctBy { movie -> movie.id },
                        page = nextPage,
                        isLoadingMore = false,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingMore = false) }
            }
        }
    }
}
