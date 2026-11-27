package com.ugurbuga.followtvmovie.core.data.local

actual class LocalStorage {
    private val map = mutableMapOf<String, String>()

    actual fun getString(key: String): String? {
        return map[key]
    }

    actual fun putString(key: String, value: String) {
        map[key] = value
    }
}
