package com.ugurbuga.followtvmovie.core.domain.movie

interface MovieRepository {
    suspend fun getPopularMovies(page: Int = 1): List<Movie>
    suspend fun getUpcomingMovies(page: Int = 1): List<Movie>
    suspend fun getMovieDetail(movieId: Int): MovieDetail
}
