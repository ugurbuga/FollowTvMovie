package com.ugurbuga.followtvmovie.core.domain.tv

class GetTvShowDetail(private val repository: TvShowRepository) {
    suspend operator fun invoke(tvId: Int): TvShowDetail = repository.getTvShowDetail(tvId)
}
