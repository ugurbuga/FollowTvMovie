package com.ugurbuga.followtvmovie.core.data.repository

import com.ugurbuga.followtvmovie.core.data.api.TmdbApi
import com.ugurbuga.followtvmovie.core.domain.search.SearchMediaType
import com.ugurbuga.followtvmovie.core.domain.search.SearchRepository
import com.ugurbuga.followtvmovie.core.domain.search.SearchResultItem

class DefaultSearchRepository(
    private val tmdbApi: TmdbApi,
) : SearchRepository {

    override suspend fun searchMulti(query: String, page: Int): List<SearchResultItem> {
        if (query.isBlank()) return emptyList()
        val dto = tmdbApi.searchMulti(query = query, page = page)
        return dto.results.mapNotNull { item ->
            when (item.mediaType) {
                "movie" -> SearchResultItem(
                    id = item.id,
                    title = item.title ?: item.name ?: "",
                    mediaType = SearchMediaType.MOVIE,
                    subtitle = item.releaseDate?.take(4),
                    imagePath = item.posterPath ?: item.backdropPath,
                    overview = item.overview,
                    voteAverage = item.voteAverage,
                )
                "tv" -> SearchResultItem(
                    id = item.id,
                    title = item.name ?: item.title ?: "",
                    mediaType = SearchMediaType.TV_SHOW,
                    subtitle = item.firstAirDate?.take(4),
                    imagePath = item.posterPath ?: item.backdropPath,
                    overview = item.overview,
                    voteAverage = item.voteAverage,
                )
                "person" -> SearchResultItem(
                    id = item.id,
                    title = item.name ?: "",
                    mediaType = SearchMediaType.PERSON,
                    subtitle = null,
                    imagePath = item.profilePath,
                    overview = null,
                    voteAverage = null,
                )
                else -> null
            }
        }
    }
}
