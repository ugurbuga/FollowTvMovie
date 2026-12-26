package com.ugurbuga.followtvmovie.core.data.api

import com.ugurbuga.followtvmovie.core.data.config.BuildConfig
import com.ugurbuga.followtvmovie.core.data.api.model.CreditResponseDto
import com.ugurbuga.followtvmovie.core.data.api.model.ImageResponseDto
import com.ugurbuga.followtvmovie.core.data.api.model.MovieDetailDto
import com.ugurbuga.followtvmovie.core.data.api.model.MoviePageDto
import com.ugurbuga.followtvmovie.core.data.api.model.PersonCombinedCreditsDto
import com.ugurbuga.followtvmovie.core.data.api.model.PersonDetailDto
import com.ugurbuga.followtvmovie.core.data.api.model.SearchResponseDto
import com.ugurbuga.followtvmovie.core.data.api.model.TvShowDetailDto
import com.ugurbuga.followtvmovie.core.data.api.model.TvShowPageDto
import com.ugurbuga.followtvmovie.core.data.api.model.VideoResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class TmdbApi(
    private val client: HttpClient = createTmdbHttpClient(),
    private val apiKey: String = BuildConfig.TMDB_API_KEY
        .trim()
        .removeSurrounding("\"")
        .removeSurrounding("'"),
    private val languageProvider: () -> String = { DEFAULT_LANGUAGE },
) {
    private val activeLanguage: String
        get() = languageProvider()

    suspend fun getPopularMovies(page: Int = 1): MoviePageDto =
        if (apiKey.isBlank()) MoviePageDto()
        else client.get("$BASE_URL/movie/popular") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("page", page)
        }.body()

    suspend fun getUpcomingMovies(page: Int = 1): MoviePageDto =
        if (apiKey.isBlank()) MoviePageDto()
        else client.get("$BASE_URL/movie/upcoming") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("page", page)
        }.body()

    suspend fun getMovieDetail(movieId: Int): MovieDetailDto =
        client.get("$BASE_URL/movie/$movieId") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
        }.body()

    suspend fun getPopularTvShows(page: Int = 1): TvShowPageDto =
        if (apiKey.isBlank()) TvShowPageDto()
        else client.get("$BASE_URL/tv/popular") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("page", page)
        }.body()

    suspend fun getTvShowDetail(tvId: Int): TvShowDetailDto =
        client.get("$BASE_URL/tv/$tvId") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
        }.body()

    suspend fun getCredits(mediaType: String, id: Int): CreditResponseDto =
        client.get("$BASE_URL/$mediaType/$id/credits") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
        }.body()

    suspend fun getVideos(mediaType: String, id: Int): VideoResponseDto =
        client.get("$BASE_URL/$mediaType/$id/videos") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
        }.body()

    suspend fun getImages(mediaType: String, id: Int): ImageResponseDto =
        client.get("$BASE_URL/$mediaType/$id/images") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("include_image_language", "null")
        }.body()

    suspend fun getSimilarMovies(movieId: Int, page: Int = 1): MoviePageDto =
        client.get("$BASE_URL/movie/$movieId/similar") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("page", page)
        }.body()

    suspend fun getRecommendedMovies(movieId: Int, page: Int = 1): MoviePageDto =
        client.get("$BASE_URL/movie/$movieId/recommendations") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("page", page)
        }.body()

    suspend fun getSimilarTvShows(tvId: Int, page: Int = 1): TvShowPageDto =
        client.get("$BASE_URL/tv/$tvId/similar") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("page", page)
        }.body()

    suspend fun getRecommendedTvShows(tvId: Int, page: Int = 1): TvShowPageDto =
        client.get("$BASE_URL/tv/$tvId/recommendations") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("page", page)
        }.body()

    suspend fun getPersonDetail(personId: Int): PersonDetailDto =
        client.get("$BASE_URL/person/$personId") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
        }.body()

    suspend fun getPersonCombinedCredits(personId: Int): PersonCombinedCreditsDto =
        client.get("$BASE_URL/person/$personId/combined_credits") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
        }.body()

    suspend fun searchMulti(query: String, page: Int = 1): SearchResponseDto =
        client.get("$BASE_URL/search/multi") {
            parameter("api_key", apiKey)
            parameter("language", activeLanguage)
            parameter("query", query)
            parameter("page", page)
        }.body()

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3"
        const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
        const val DEFAULT_LANGUAGE = "en-US"
    }
}
