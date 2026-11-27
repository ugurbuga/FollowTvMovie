package com.ugurbuga.followtvmovie.feature.video

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink

@Composable
actual fun VideoPlayerView(videoKey: String, modifier: Modifier) {
    val uriHandler = LocalUriHandler.current
    Box(
        modifier = modifier
            .background(Color.Black)
            .clickable {
                try {
                    uriHandler.openUri("https://www.youtube.com/watch?v=$videoKey")
                } catch (_: Exception) {}
            },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = "https://img.youtube.com/vi/$videoKey/hqdefault.jpg",
            contentDescription = "YouTube Video",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(AccentPink),
            contentAlignment = Alignment.Center,
        ) {
            Text("▶", color = Color.White, fontSize = 24.sp)
        }
    }
}
