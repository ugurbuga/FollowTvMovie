package com.ugurbuga.followtvmovie.feature.tvdetail

import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.tv.TvShowDetail

data class TvDetailUiState(
    val isLoading: Boolean = false,
    val tvShow: TvShowDetail? = null,
    val savedStatus: WatchStatus? = null,
    val showBottomSheet: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
)
