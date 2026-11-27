package com.ugurbuga.followtvmovie.core.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreditResponseDto(
    @SerialName("cast") val cast: List<CastDto> = emptyList(),
)

@Serializable
data class CastDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String,
    @SerialName("character") val character: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
)

@Serializable
data class VideoResponseDto(
    @SerialName("results") val results: List<VideoDto> = emptyList(),
)

@Serializable
data class VideoDto(
    @SerialName("name") val name: String,
    @SerialName("key") val key: String,
    @SerialName("site") val site: String,
    @SerialName("type") val type: String,
)

@Serializable
data class ImageResponseDto(
    @SerialName("backdrops") val backdrops: List<ImageDto> = emptyList(),
    @SerialName("posters") val posters: List<ImageDto> = emptyList(),
)

@Serializable
data class ImageDto(
    @SerialName("file_path") val filePath: String,
)
