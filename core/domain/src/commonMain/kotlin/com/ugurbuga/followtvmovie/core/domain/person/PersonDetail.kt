package com.ugurbuga.followtvmovie.core.domain.person

import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow

data class PersonDetail(
    val id: Int,
    val name: String,
    val biography: String,
    val birthday: String?,
    val deathday: String?,
    val placeOfBirth: String?,
    val profilePath: String?,
    val knownForDepartment: String?,
    val movies: List<Movie>,
    val tvShows: List<TvShow>,
)

interface PersonRepository {
    suspend fun getPersonDetail(personId: Int): Result<PersonDetail>
}

class GetPersonDetail(
    private val personRepository: PersonRepository,
) {
    suspend operator fun invoke(personId: Int): Result<PersonDetail> {
        return personRepository.getPersonDetail(personId)
    }
}
