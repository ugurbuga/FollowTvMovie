package com.ugurbuga.followtvmovie

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    val windowState = remember { WindowStateManager.loadWindowState() }

    DisposableEffect(windowState) {
        onDispose {
            WindowStateManager.saveWindowState(windowState)
        }
    }

    Window(
        onCloseRequest = {
            WindowStateManager.saveWindowState(windowState)
            exitApplication()
        },
        state = windowState,
        title = "FollowTvMovie",
    ) {
        App()
    }
}
