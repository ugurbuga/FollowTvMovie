package com.ugurbuga.followtvmovie.core.domain.tv

interface TvShowRepository {
    suspend fun getPopularTvShows(page: Int = 1): List<TvShow>
    suspend fun getTvShowDetail(tvId: Int): TvShowDetail
}
