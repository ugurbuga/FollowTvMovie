package com.ugurbuga.followtvmovie.feature.video

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

@Composable
actual fun VideoPlayerView(videoKey: String, modifier: Modifier) {
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        modifier = modifier,
        factory = { context ->
            val playerView = YouTubePlayerView(context).apply {
                enableAutomaticInitialization = false
            }
            lifecycleOwner.lifecycle.addObserver(playerView)

            val iFramePlayerOptions = IFramePlayerOptions.Builder(context)
                .controls(1)
                .autoplay(1)
                .rel(0)
                .build()

            playerView.initialize(
                youTubePlayerListener = object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        youTubePlayer.loadVideo(videoKey, 0f)
                    }
                },
                handleNetworkEvents = true,
                playerOptions = iFramePlayerOptions,
            )
            playerView
        },
        onRelease = { playerView ->
            lifecycleOwner.lifecycle.removeObserver(playerView)
            playerView.release()
        },
    )
}
