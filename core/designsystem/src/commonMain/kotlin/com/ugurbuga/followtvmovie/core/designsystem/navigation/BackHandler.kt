package com.ugurbuga.followtvmovie.core.designsystem.navigation

import androidx.compose.runtime.Composable

@Composable
expect fun SystemBackHandler(enabled: Boolean = true, onBack: () -> Unit)
