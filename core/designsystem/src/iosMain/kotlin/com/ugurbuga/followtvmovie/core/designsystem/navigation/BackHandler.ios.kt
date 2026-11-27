package com.ugurbuga.followtvmovie.core.designsystem.navigation

import androidx.compose.runtime.Composable

@Composable
actual fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS handles swipe-back at the navigation/view controller level
}
