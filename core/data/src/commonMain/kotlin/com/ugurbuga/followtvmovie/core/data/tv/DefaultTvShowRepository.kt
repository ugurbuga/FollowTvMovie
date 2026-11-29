package com.ugurbuga.followtvmovie.core.data.tv

import com.ugurbuga.followtvmovie.core.data.api.TmdbApi
import com.ugurbuga.followtvmovie.core.domain.common.Cast
import com.ugurbuga.followtvmovie.core.domain.common.Video
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow
import com.ugurbuga.followtvmovie.core.domain.tv.TvShowDetail
import com.ugurbuga.followtvmovie.core.domain.tv.TvShowRepository

class DefaultTvShowRepository(private val api: TmdbApi) : TvShowRepository {
    override suspend fun getPopularTvShows(page: Int): List<TvShow> =
        api.getPopularTvShows(page).results.map { dto ->
            TvShow(
                id = dto.id,
                name = dto.name,
                overview = dto.overview,
                firstAirDate = dto.firstAirDate,
                posterPath = dto.posterPath,
                voteAverage = dto.voteAverage,
            )
        }

    override suspend fun getTvShowDetail(tvId: Int): TvShowDetail {
        val dto = api.getTvShowDetail(tvId)
        val credits = try { api.getCredits("tv", tvId) } catch (e: Exception) { null }
        val videos = try { api.getVideos("tv", tvId) } catch (e: Exception) { null }
        val images = try { api.getImages("tv", tvId) } catch (e: Exception) { null }
        val similar = try { api.getSimilarTvShows(tvId) } catch (e: Exception) { null }
        val recommendations = try { api.getRecommendedTvShows(tvId) } catch (e: Exception) { null }

        return TvShowDetail(
            id = dto.id,
            name = dto.name,
            originalName = dto.originalName,
            overview = dto.overview,
            firstAirDate = dto.firstAirDate,
            posterPath = dto.posterPath,
            backdropPath = dto.backdropPath,
            voteAverage = dto.voteAverage,
            numberOfEpisodes = dto.numberOfEpisodes,
            numberOfSeasons = dto.numberOfSeasons,
            genres = dto.genres.map { it.name },
            casts = credits?.cast?.map { Cast(id = it.id, name = it.name, character = it.character, profilePath = it.profilePath) } ?: emptyList(),
            videos = videos?.results?.map { Video(name = it.name, key = it.key, site = it.site, type = it.type) } ?: emptyList(),
            images = (images?.backdrops?.map { it.filePath } ?: emptyList()) + (images?.posters?.map { it.filePath } ?: emptyList()),
            similar = similar?.results?.map { TvShow(id = it.id, name = it.name, overview = it.overview, firstAirDate = it.firstAirDate, posterPath = it.posterPath, voteAverage = it.voteAverage) } ?: emptyList(),
            recommendations = recommendations?.results?.map { TvShow(id = it.id, name = it.name, overview = it.overview, firstAirDate = it.firstAirDate, posterPath = it.posterPath, voteAverage = it.voteAverage) } ?: emptyList(),
            nextEpisodeAirDate = dto.nextEpisodeToAir?.airDate,
        )
    }
}
