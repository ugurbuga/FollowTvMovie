package com.ugurbuga.followtvmovie.core.data.sync

import com.ugurbuga.followtvmovie.core.data.api.TmdbApi
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaRepository
import kotlinx.coroutines.flow.firstOrNull

class TvShowSyncManager(
    private val savedMediaRepository: SavedMediaRepository,
    private val tmdbApi: TmdbApi,
) {
    suspend fun syncSavedTvShows() {
        try {
            val savedItems = savedMediaRepository.getSavedItems().firstOrNull() ?: return
            val savedTvShows = savedItems.filter { it.mediaType == MediaType.TV_SHOW }

            for (item in savedTvShows) {
                try {
                    val detailDto = tmdbApi.getTvShowDetail(item.id)
                    val updatedNextEpisodeAirDate = detailDto.nextEpisodeToAir?.airDate
                    if (updatedNextEpisodeAirDate != item.nextEpisodeAirDate || detailDto.firstAirDate != item.releaseDate) {
                        val updatedItem = item.copy(
                            nextEpisodeAirDate = updatedNextEpisodeAirDate,
                            releaseDate = detailDto.firstAirDate ?: item.releaseDate,
                        )
                        savedMediaRepository.saveItem(updatedItem)
                    }
                } catch (e: Exception) {
                    // Ignore network error for individual show sync
                }
            }
        } catch (e: Exception) {
            // Ignore top level exception
        }
    }
}
