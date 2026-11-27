package com.ugurbuga.followtvmovie.feature.video

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.multiplatform.webview.web.WebView
import com.multiplatform.webview.web.rememberWebViewStateWithHTMLData

@Composable
actual fun VideoPlayerView(videoKey: String, modifier: Modifier) {
    val embedUrl = "https://www.youtube.com/embed/$videoKey?autoplay=1&mute=0&playsinline=1&enablejsapi=1&origin=https://followtvmovie.app"
    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <meta name="referrer" content="strict-origin-when-cross-origin">
            <style>
                html, body { margin: 0; padding: 0; background-color: #000000; width: 100%; height: 100%; overflow: hidden; }
                iframe { width: 100%; height: 100%; border: 0; }
            </style>
        </head>
        <body>
            <iframe
                src="$embedUrl"
                referrerpolicy="strict-origin-when-cross-origin"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                allowfullscreen>
            </iframe>
        </body>
        </html>
    """.trimIndent()

    val webViewState = rememberWebViewStateWithHTMLData(data = htmlContent, baseUrl = "https://followtvmovie.app")

    WebView(
        state = webViewState,
        modifier = modifier,
    )
}
