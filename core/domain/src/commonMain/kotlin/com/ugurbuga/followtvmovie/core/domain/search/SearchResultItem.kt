package com.ugurbuga.followtvmovie.core.domain.search

enum class SearchMediaType {
    MOVIE,
    TV_SHOW,
    PERSON,
}

data class SearchResultItem(
    val id: Int,
    val title: String,
    val mediaType: SearchMediaType,
    val subtitle: String? = null,
    val imagePath: String? = null,
    val overview: String? = null,
    val voteAverage: Double? = null,
)
