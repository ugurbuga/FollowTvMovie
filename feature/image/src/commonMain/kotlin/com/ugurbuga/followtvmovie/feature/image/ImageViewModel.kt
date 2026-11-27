package com.ugurbuga.followtvmovie.feature.image

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ImageViewModel(
    imageUrls: List<String>,
    initialIndex: Int,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ImageUiState(imageUrls = imageUrls, currentIndex = initialIndex))
    val uiState: StateFlow<ImageUiState> = _uiState
}
