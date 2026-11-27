package com.ugurbuga.followtvmovie.feature.video

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun VideoPlayerView(videoKey: String, modifier: Modifier = Modifier)
