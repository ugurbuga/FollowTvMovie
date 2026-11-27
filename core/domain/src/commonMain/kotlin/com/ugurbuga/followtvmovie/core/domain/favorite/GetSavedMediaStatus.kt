package com.ugurbuga.followtvmovie.core.domain.favorite

class GetSavedMediaStatus(
    private val repository: SavedMediaRepository,
) {
    suspend operator fun invoke(id: Int, mediaType: MediaType): SavedMediaItem? {
        return repository.getItem(id, mediaType)
    }
}
