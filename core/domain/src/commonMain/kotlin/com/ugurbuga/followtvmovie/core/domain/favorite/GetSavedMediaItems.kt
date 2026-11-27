package com.ugurbuga.followtvmovie.core.domain.favorite

import kotlinx.coroutines.flow.Flow

class GetSavedMediaItems(
    private val repository: SavedMediaRepository,
) {
    operator fun invoke(mediaType: MediaType, status: WatchStatus): Flow<List<SavedMediaItem>> {
        return repository.getSavedItemsByStatus(mediaType, status)
    }

    fun all(): Flow<List<SavedMediaItem>> {
        return repository.getSavedItems()
    }
}
