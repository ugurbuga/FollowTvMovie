package com.ugurbuga.followtvmovie.feature.video

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class VideoViewModel(
    videoKey: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(VideoUiState(videoKey = videoKey))
    val uiState: StateFlow<VideoUiState> = _uiState
}
