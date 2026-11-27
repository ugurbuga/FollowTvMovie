package com.ugurbuga.followtvmovie.core.data.local

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

actual fun getDeviceLanguage(): String {
    return try {
        val preferred = NSLocale.preferredLanguages.firstOrNull() as? String
        preferred?.substringBefore("-")?.substringBefore("_") ?: "en"
    } catch (_: Exception) {
        "en"
    }
}

actual fun applyPlatformLanguage(languageCode: String?) {
}
