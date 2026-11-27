package com.ugurbuga.followtvmovie.core.domain.movie

class GetUpcomingMovies(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(page: Int = 1): List<Movie> = repository.getUpcomingMovies(page)
}
