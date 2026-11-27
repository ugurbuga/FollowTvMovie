package com.ugurbuga.followtvmovie.feature.video

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIApplication
import platform.UIKit.UIInterfaceOrientationMaskLandscape
import platform.UIKit.UIInterfaceOrientationMaskPortrait
import platform.UIKit.UIWindowScene
import platform.UIKit.UIWindowSceneGeometryPreferencesIOS

@OptIn(ExperimentalForeignApi::class)
private fun requestIosOrientation(landscape: Boolean) {
    try {
        val windowScene = UIApplication.sharedApplication.connectedScenes.firstOrNull() as? UIWindowScene
        if (windowScene != null) {
            val mask = if (landscape) UIInterfaceOrientationMaskLandscape else UIInterfaceOrientationMaskPortrait
            val preferences = UIWindowSceneGeometryPreferencesIOS(mask)
            windowScene.requestGeometryUpdateWithPreferences(preferences) { _ -> }
        }
    } catch (_: Throwable) {}
}

@Composable
actual fun LockScreenOrientation(landscape: Boolean) {
    DisposableEffect(landscape) {
        requestIosOrientation(landscape = landscape)
        onDispose {
            requestIosOrientation(landscape = false)
        }
    }
}
