package com.ugurbuga.followtvmovie.core.domain.movie

class GetMovieDetail(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int): MovieDetail = repository.getMovieDetail(movieId)
}
