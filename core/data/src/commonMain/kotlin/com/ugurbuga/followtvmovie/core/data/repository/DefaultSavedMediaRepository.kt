package com.ugurbuga.followtvmovie.core.data.repository

import com.ugurbuga.followtvmovie.core.data.local.LocalStorage
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaRepository
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DefaultSavedMediaRepository(
    private val localStorage: LocalStorage = LocalStorage(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : SavedMediaRepository {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private val key = "saved_media_items_v1"

    private val _itemsFlow = MutableStateFlow<List<SavedMediaItem>>(loadItems())
    val itemsFlow = _itemsFlow.asStateFlow()

    private fun loadItems(): List<SavedMediaItem> {
        return try {
            val jsonStr = localStorage.getString(key) ?: return emptyList()
            json.decodeFromString(jsonStr)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveItems(items: List<SavedMediaItem>) {
        try {
            val jsonStr = json.encodeToString(items)
            localStorage.putString(key, jsonStr)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getSavedItems(): Flow<List<SavedMediaItem>> = itemsFlow

    override fun getSavedItemsByStatus(mediaType: MediaType, status: WatchStatus): Flow<List<SavedMediaItem>> {
        return itemsFlow.map { list ->
            list.filter { it.mediaType == mediaType && it.status == status }
        }
    }

    override suspend fun saveItem(item: SavedMediaItem) {
        val current = _itemsFlow.value
        val updated = current.filterNot { it.id == item.id && it.mediaType == item.mediaType } + item
        // Optimistic instant memory update so UI reacts immediately without freeze
        _itemsFlow.value = updated
        withContext(ioDispatcher) {
            saveItems(updated)
        }
    }

    override suspend fun removeItem(id: Int, mediaType: MediaType) {
        val current = _itemsFlow.value
        val updated = current.filterNot { it.id == id && it.mediaType == mediaType }
        // Optimistic instant memory update so UI reacts immediately without freeze
        _itemsFlow.value = updated
        withContext(ioDispatcher) {
            saveItems(updated)
        }
    }

    override suspend fun getItem(id: Int, mediaType: MediaType): SavedMediaItem? {
        return _itemsFlow.value.find { it.id == id && it.mediaType == mediaType }
    }
}
