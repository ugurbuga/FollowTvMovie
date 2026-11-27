package com.ugurbuga.followtvmovie.core.data.local

import java.util.Locale

actual fun getDeviceLanguage(): String {
    return try {
        Locale.getDefault().language
    } catch (_: Exception) {
        "en"
    }
}

actual fun applyPlatformLanguage(languageCode: String?) {
    try {
        val targetLocale = if (!languageCode.isNullOrBlank()) {
            Locale.forLanguageTag(languageCode)
        } else {
            Locale.forLanguageTag(getDeviceLanguage())
        }
        Locale.setDefault(targetLocale)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
