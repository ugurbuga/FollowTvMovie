package com.ugurbuga.followtvmovie.feature.discover

import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow

data class DiscoverUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val moviesPage: Int = 1,
    val isLoadingMoreMovies: Boolean = false,
    val upcomingMovies: List<Movie> = emptyList(),
    val upcomingPage: Int = 1,
    val isLoadingMoreUpcoming: Boolean = false,
    val tvShows: List<TvShow> = emptyList(),
    val tvPage: Int = 1,
    val isLoadingMoreTv: Boolean = false,
    val errorMessage: String? = null,
)
