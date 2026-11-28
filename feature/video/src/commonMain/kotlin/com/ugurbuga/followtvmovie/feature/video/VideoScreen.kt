package com.ugurbuga.followtvmovie.feature.video

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvBackButton
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode

@Composable
fun VideoRoute(
    viewModel: VideoViewModel,
    onBackClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    VideoScreen(
        state = state,
        onBackClick = onBackClick,
    )
}

@Composable
fun VideoScreen(
    state: VideoUiState,
    onBackClick: () -> Unit,
) {
    LockScreenOrientation(landscape = true)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Fullscreen In-App YouTube Player
            if (state.videoKey.isNotBlank()) {
                VideoPlayerView(
                    videoKey = state.videoKey,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Video Key Missing", color = Color.White)
                }
            }

            // Top-left floating Back Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                FollowTvBackButton(
                    onClick = onBackClick,
                    containerColor = Color.Black.copy(alpha = 0.6f),
                    contentColor = Color.White,
                )
            }
        }
    }
}

@Preview(name = "[Screen] [15] [VideoScreen] [Light]")
@Composable
fun VideoScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        VideoScreen(
            state = VideoUiState(videoKey = "dQw4w9WgXcQ"),
            onBackClick = {},
        )
    }
}

@Preview(name = "[Screen] [15] [VideoScreen] [Dark]")
@Composable
fun VideoScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        VideoScreen(
            state = VideoUiState(videoKey = "dQw4w9WgXcQ"),
            onBackClick = {},
        )
    }
}
