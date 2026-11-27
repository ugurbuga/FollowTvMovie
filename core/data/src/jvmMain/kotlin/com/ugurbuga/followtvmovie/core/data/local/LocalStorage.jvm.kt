package com.ugurbuga.followtvmovie.core.data.local

import java.util.prefs.Preferences

actual class LocalStorage {
    private val prefs: Preferences = Preferences.userRoot().node("com.ugurbuga.followtvmovie")

    actual fun getString(key: String): String? {
        return try {
            prefs.get(key, null)
        } catch (e: Exception) {
            null
        }
    }

    actual fun putString(key: String, value: String) {
        try {
            prefs.put(key, value)
            prefs.flush()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
