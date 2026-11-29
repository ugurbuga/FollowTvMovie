package com.ugurbuga.followtvmovie.core.domain.movie

import com.ugurbuga.followtvmovie.core.domain.common.Cast
import com.ugurbuga.followtvmovie.core.domain.common.Video

data class MovieDetail(
    val id: Int,
    val title: String,
    val originalTitle: String?,
    val overview: String,
    val releaseDate: String?,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val runtime: Int?,
    val genres: List<String>,
    val casts: List<Cast> = emptyList(),
    val videos: List<Video> = emptyList(),
    val images: List<String> = emptyList(),
    val similar: List<Movie> = emptyList(),
    val recommendations: List<Movie> = emptyList(),
)
