package com.ugurbuga.followtvmovie.core.data.local

import kotlinx.browser.window

actual class LocalStorage {
    actual fun getString(key: String): String? {
        return try {
            window.localStorage.getItem(key)
        } catch (e: Exception) {
            null
        }
    }

    actual fun putString(key: String, value: String) {
        try {
            window.localStorage.setItem(key, value)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
