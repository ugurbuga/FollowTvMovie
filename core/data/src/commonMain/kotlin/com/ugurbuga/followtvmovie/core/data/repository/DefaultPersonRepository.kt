package com.ugurbuga.followtvmovie.core.data.repository

import com.ugurbuga.followtvmovie.core.data.api.TmdbApi
import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import com.ugurbuga.followtvmovie.core.domain.person.PersonDetail
import com.ugurbuga.followtvmovie.core.domain.person.PersonRepository
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class DefaultPersonRepository(
    private val api: TmdbApi,
) : PersonRepository {

    override suspend fun getPersonDetail(personId: Int): Result<PersonDetail> = runCatching {
        coroutineScope {
            val detailDeferred = async { api.getPersonDetail(personId) }
            val creditsDeferred = async { runCatching { api.getPersonCombinedCredits(personId) }.getOrNull() }

            val detail = detailDeferred.await()
            val credits = creditsDeferred.await()

            val castItems = credits?.cast.orEmpty()
            val movies = castItems.filter { it.mediaType == "movie" || (it.mediaType == null && it.title != null) }.map { credit ->
                Movie(
                    id = credit.id,
                    title = credit.title ?: credit.name.orEmpty(),
                    releaseDate = credit.releaseDate,
                    posterPath = credit.posterPath,
                )
            }

            val tvShows = castItems.filter { it.mediaType == "tv" || (it.mediaType == null && it.name != null && it.title == null) }.map { credit ->
                TvShow(
                    id = credit.id,
                    name = credit.name ?: credit.title.orEmpty(),
                    overview = "",
                    firstAirDate = credit.firstAirDate ?: credit.releaseDate,
                    posterPath = credit.posterPath,
                    voteAverage = credit.voteAverage ?: 0.0,
                )
            }

            PersonDetail(
                id = detail.id,
                name = detail.name,
                biography = detail.biography.orEmpty(),
                birthday = detail.birthday,
                deathday = detail.deathday,
                placeOfBirth = detail.placeOfBirth,
                profilePath = detail.profilePath,
                knownForDepartment = detail.knownForDepartment,
                movies = movies,
                tvShows = tvShows,
            )
        }
    }
}
