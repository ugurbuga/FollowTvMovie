package com.ugurbuga.followtvmovie.core.data.local

import android.os.LocaleList
import java.util.Locale

actual fun getDeviceLanguage(): String {
    return try {
        LocaleList.getDefault().get(0)?.language ?: Locale.getDefault().language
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
        LocaleList.setDefault(LocaleList(targetLocale))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
