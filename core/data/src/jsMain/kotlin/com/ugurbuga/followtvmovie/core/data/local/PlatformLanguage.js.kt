package com.ugurbuga.followtvmovie.core.data.local

import kotlinx.browser.window

actual fun getDeviceLanguage(): String {
    return try {
        val navLang = window.navigator.language
        navLang.substringBefore("-")
    } catch (_: Exception) {
        "en"
    }
}

actual fun applyPlatformLanguage(languageCode: String?) {
}
