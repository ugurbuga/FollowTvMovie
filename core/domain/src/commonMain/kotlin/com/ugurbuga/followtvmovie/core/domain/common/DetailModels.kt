package com.ugurbuga.followtvmovie.core.domain.common

data class Cast(
    val id: Int = 0,
    val name: String,
    val character: String?,
    val profilePath: String?,
)

data class Video(
    val name: String,
    val key: String,
    val site: String,
    val type: String,
)
