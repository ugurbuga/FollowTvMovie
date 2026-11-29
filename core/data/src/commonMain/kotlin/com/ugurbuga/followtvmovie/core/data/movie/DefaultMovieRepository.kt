package com.ugurbuga.followtvmovie.core.data.movie

import com.ugurbuga.followtvmovie.core.data.api.TmdbApi
import com.ugurbuga.followtvmovie.core.domain.common.Cast
import com.ugurbuga.followtvmovie.core.domain.common.Video
import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import com.ugurbuga.followtvmovie.core.domain.movie.MovieDetail
import com.ugurbuga.followtvmovie.core.domain.movie.MovieRepository

import com.ugurbuga.followtvmovie.core.domain.common.isFutureDate

class DefaultMovieRepository(
    private val tmdbApi: TmdbApi,
) : MovieRepository {
    override suspend fun getPopularMovies(page: Int): List<Movie> =
        tmdbApi.getPopularMovies(page).results.map { movie ->
            Movie(
                id = movie.id,
                title = movie.title,
                releaseDate = movie.releaseDate,
                posterPath = movie.posterPath,
            )
        }

    override suspend fun getUpcomingMovies(page: Int): List<Movie> {
        var currentPage = page
        val maxPagesToFetch = page + 5
        val resultList = mutableListOf<Movie>()

        while (resultList.isEmpty() && currentPage <= maxPagesToFetch) {
            val response = tmdbApi.getUpcomingMovies(currentPage)
            val filtered = response.results
                .map { movie ->
                    Movie(
                        id = movie.id,
                        title = movie.title,
                        releaseDate = movie.releaseDate,
                        posterPath = movie.posterPath,
                    )
                }
                .filter { isFutureDate(it.releaseDate) }

            resultList.addAll(filtered)
            if (currentPage >= response.totalPages) break
            currentPage++
        }

        return resultList.distinctBy { it.id }
    }

    override suspend fun getMovieDetail(movieId: Int): MovieDetail {
        val dto = tmdbApi.getMovieDetail(movieId)
        val credits = try { tmdbApi.getCredits("movie", movieId) } catch (e: Exception) { null }
        val videos = try { tmdbApi.getVideos("movie", movieId) } catch (e: Exception) { null }
        val images = try { tmdbApi.getImages("movie", movieId) } catch (e: Exception) { null }
        val similar = try { tmdbApi.getSimilarMovies(movieId) } catch (e: Exception) { null }
        val recommendations = try { tmdbApi.getRecommendedMovies(movieId) } catch (e: Exception) { null }

        return MovieDetail(
            id = dto.id,
            title = dto.title,
            originalTitle = dto.originalTitle,
            overview = dto.overview,
            releaseDate = dto.releaseDate,
            posterPath = dto.posterPath,
            backdropPath = dto.backdropPath,
            voteAverage = dto.voteAverage,
            runtime = dto.runtime,
            genres = dto.genres.map { it.name },
            casts = credits?.cast?.map { Cast(id = it.id, name = it.name, character = it.character, profilePath = it.profilePath) } ?: emptyList(),
            videos = videos?.results?.map { Video(name = it.name, key = it.key, site = it.site, type = it.type) } ?: emptyList(),
            images = (images?.backdrops?.map { it.filePath } ?: emptyList()) + (images?.posters?.map { it.filePath } ?: emptyList()),
            similar = similar?.results?.map { Movie(id = it.id, title = it.title, releaseDate = it.releaseDate, posterPath = it.posterPath) } ?: emptyList(),
            recommendations = recommendations?.results?.map { Movie(id = it.id, title = it.title, releaseDate = it.releaseDate, posterPath = it.posterPath) } ?: emptyList(),
        )
    }
}
