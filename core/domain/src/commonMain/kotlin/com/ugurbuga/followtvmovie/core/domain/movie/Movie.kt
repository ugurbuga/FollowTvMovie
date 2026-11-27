package com.ugurbuga.followtvmovie.core.domain.movie

data class Movie(
    val id: Int,
    val title: String,
    val releaseDate: String?,
    val posterPath: String?,
)
