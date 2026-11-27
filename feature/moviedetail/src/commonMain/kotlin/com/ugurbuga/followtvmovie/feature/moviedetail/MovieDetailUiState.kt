package com.ugurbuga.followtvmovie.feature.moviedetail

import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.movie.MovieDetail

data class MovieDetailUiState(
    val isLoading: Boolean = false,
    val movie: MovieDetail? = null,
    val savedStatus: WatchStatus? = null,
    val showBottomSheet: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
)
