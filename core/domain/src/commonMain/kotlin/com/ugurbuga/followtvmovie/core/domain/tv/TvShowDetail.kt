package com.ugurbuga.followtvmovie.core.domain.tv

import com.ugurbuga.followtvmovie.core.domain.common.Cast
import com.ugurbuga.followtvmovie.core.domain.common.Video

data class TvShowDetail(
    val id: Int,
    val name: String,
    val originalName: String?,
    val overview: String,
    val firstAirDate: String?,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val numberOfEpisodes: Int?,
    val numberOfSeasons: Int?,
    val genres: List<String>,
    val casts: List<Cast> = emptyList(),
    val videos: List<Video> = emptyList(),
    val images: List<String> = emptyList(),
    val similar: List<TvShow> = emptyList(),
    val recommendations: List<TvShow> = emptyList(),
    val nextEpisodeAirDate: String? = null,
)
