package com.ugurbuga.followtvmovie.core.domain.tv

data class TvShow(
    val id: Int,
    val name: String,
    val overview: String,
    val firstAirDate: String?,
    val posterPath: String?,
    val voteAverage: Double,
)
