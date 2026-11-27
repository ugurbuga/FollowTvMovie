package com.ugurbuga.followtvmovie.core.domain.tv

class GetPopularTvShows(
    private val tvShowRepository: TvShowRepository,
) {
    suspend operator fun invoke(page: Int = 1): List<TvShow> = tvShowRepository.getPopularTvShows(page)
}
