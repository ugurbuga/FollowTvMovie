package com.ugurbuga.followtvmovie.core.domain.favorite

class SaveMediaItem(
    private val repository: SavedMediaRepository,
) {
    suspend operator fun invoke(item: SavedMediaItem) {
        repository.saveItem(item)
    }
}
