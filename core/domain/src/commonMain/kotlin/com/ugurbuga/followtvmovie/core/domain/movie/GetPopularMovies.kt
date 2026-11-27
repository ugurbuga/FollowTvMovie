package com.ugurbuga.followtvmovie.core.domain.movie

class GetPopularMovies(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(page: Int = 1): List<Movie> = repository.getPopularMovies(page)
}
