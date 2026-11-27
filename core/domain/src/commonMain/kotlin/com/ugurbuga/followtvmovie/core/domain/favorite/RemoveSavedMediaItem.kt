package com.ugurbuga.followtvmovie.core.domain.favorite

class RemoveSavedMediaItem(
    private val repository: SavedMediaRepository,
) {
    suspend operator fun invoke(id: Int, mediaType: MediaType) {
        repository.removeItem(id, mediaType)
    }
}
