package com.ugurbuga.followtvmovie.core.domain.favorite

import kotlinx.serialization.Serializable

@Serializable
enum class MediaType {
    MOVIE,
    TV_SHOW,
    PERSON,
}

@Serializable
enum class WatchStatus {
    WATCH_LATER,
    WATCHED,
    FAVORITE,
}

@Serializable
data class SavedMediaItem(
    val id: Int,
    val mediaType: MediaType,
    val status: WatchStatus,
    val title: String,
    val posterPath: String?,
    val releaseDate: String?,
    val voteAverage: Double? = null,
    val savedAt: Long = 0L,
    val nextEpisodeAirDate: String? = null,
)
