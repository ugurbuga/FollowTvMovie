package com.ugurbuga.followtvmovie

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import java.util.prefs.Preferences

object WindowStateManager {
    private const val KEY_WIDTH = "window_width"
    private const val KEY_HEIGHT = "window_height"
    private const val KEY_X = "window_x"
    private const val KEY_Y = "window_y"
    private const val KEY_PLACEMENT = "window_placement"

    // Default 16:9 aspect ratio size (1280x720)
    private val DEFAULT_WIDTH = 1280.dp
    private val DEFAULT_HEIGHT = 720.dp

    private val preferences: Preferences by lazy {
        Preferences.userNodeForPackage(WindowStateManager::class.java)
    }

    fun loadWindowState(): WindowState {
        val width = preferences.getFloat(KEY_WIDTH, DEFAULT_WIDTH.value).dp
        val height = preferences.getFloat(KEY_HEIGHT, DEFAULT_HEIGHT.value).dp

        val hasPosition = preferences.get(KEY_X, null) != null && preferences.get(KEY_Y, null) != null
        val position = if (hasPosition) {
            val x = preferences.getFloat(KEY_X, 0f).dp
            val y = preferences.getFloat(KEY_Y, 0f).dp
            WindowPosition(x, y)
        } else {
            WindowPosition.PlatformDefault
        }

        val placementName = preferences.get(KEY_PLACEMENT, WindowPlacement.Floating.name)
        val placement = try {
            WindowPlacement.valueOf(placementName)
        } catch (_: Exception) {
            WindowPlacement.Floating
        }

        return WindowState(
            placement = placement,
            position = position,
            size = DpSize(width, height),
        )
    }

    fun saveWindowState(windowState: WindowState) {
        try {
            preferences.put(KEY_PLACEMENT, windowState.placement.name)
            if (windowState.placement == WindowPlacement.Floating) {
                preferences.putFloat(KEY_WIDTH, windowState.size.width.value)
                preferences.putFloat(KEY_HEIGHT, windowState.size.height.value)

                val position = windowState.position
                if (position is WindowPosition.Absolute) {
                    preferences.putFloat(KEY_X, position.x.value)
                    preferences.putFloat(KEY_Y, position.y.value)
                }
            }
            preferences.flush()
        } catch (_: Exception) {}
    }
}
