package com.ugurbuga.followtvmovie.core.domain.favorite

import kotlinx.coroutines.flow.Flow

interface SavedMediaRepository {
    fun getSavedItems(): Flow<List<SavedMediaItem>>
    fun getSavedItemsByStatus(mediaType: MediaType, status: WatchStatus): Flow<List<SavedMediaItem>>
    suspend fun saveItem(item: SavedMediaItem)
    suspend fun removeItem(id: Int, mediaType: MediaType)
    suspend fun getItem(id: Int, mediaType: MediaType): SavedMediaItem?
}
