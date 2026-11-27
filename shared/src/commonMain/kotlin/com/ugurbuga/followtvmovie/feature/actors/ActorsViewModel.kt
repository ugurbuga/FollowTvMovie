package com.ugurbuga.followtvmovie.feature.actors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaItems
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ActorsUiState(
    val items: List<SavedMediaItem> = emptyList(),
)

class ActorsViewModel(
    getSavedMediaItems: GetSavedMediaItems,
) : ViewModel() {

    val uiState: StateFlow<ActorsUiState> = getSavedMediaItems.all()
        .map { list ->
            val persons = list.filter { it.mediaType == MediaType.PERSON }
            ActorsUiState(items = persons)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ActorsUiState(),
        )
}
