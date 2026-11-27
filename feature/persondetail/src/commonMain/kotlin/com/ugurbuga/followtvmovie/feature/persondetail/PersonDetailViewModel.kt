package com.ugurbuga.followtvmovie.feature.persondetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ugurbuga.followtvmovie.core.domain.favorite.GetSavedMediaStatus
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.RemoveSavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SaveMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.person.GetPersonDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PersonDetailViewModel(
    private val personId: Int,
    private val getPersonDetail: GetPersonDetail,
    private val getSavedMediaStatus: GetSavedMediaStatus,
    private val saveMediaItem: SaveMediaItem,
    private val removeSavedMediaItem: RemoveSavedMediaItem,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonDetailUiState())
    val uiState: StateFlow<PersonDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
        checkSavedStatus()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getPersonDetail(personId)
                .onSuccess { person ->
                    _uiState.update { it.copy(isLoading = false, person = person) }
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = throwable.message ?: "Error loading person details") }
                }
        }
    }

    private fun checkSavedStatus() {
        viewModelScope.launch {
            val savedItem = getSavedMediaStatus(personId, MediaType.PERSON)
            _uiState.update { it.copy(savedStatus = savedItem?.status) }
        }
    }

    fun toggleSaveStatus() {
        val person = _uiState.value.person ?: return
        viewModelScope.launch {
            if (_uiState.value.savedStatus != null) {
                removeSavedMediaItem(personId, MediaType.PERSON)
                _uiState.update { it.copy(savedStatus = null) }
            } else {
                val savedItem = SavedMediaItem(
                    id = person.id,
                    mediaType = MediaType.PERSON,
                    status = WatchStatus.FAVORITE,
                    title = person.name,
                    posterPath = person.profilePath,
                    releaseDate = null,
                )
                saveMediaItem(savedItem)
                _uiState.update { it.copy(savedStatus = WatchStatus.FAVORITE) }
            }
        }
    }

    fun setWatchStatus(status: WatchStatus) {
        val person = _uiState.value.person ?: return
        viewModelScope.launch {
            val savedItem = SavedMediaItem(
                id = person.id,
                mediaType = MediaType.PERSON,
                status = status,
                title = person.name,
                posterPath = person.profilePath,
                releaseDate = null,
            )
            saveMediaItem(savedItem)
            _uiState.update { it.copy(savedStatus = status) }
        }
    }

    fun removeFromSaved() {
        viewModelScope.launch {
            removeSavedMediaItem(personId, MediaType.PERSON)
            _uiState.update { it.copy(savedStatus = null) }
        }
    }
}
