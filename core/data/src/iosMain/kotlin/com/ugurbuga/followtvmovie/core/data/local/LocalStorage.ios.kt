package com.ugurbuga.followtvmovie.core.data.local

import platform.Foundation.NSUserDefaults

actual class LocalStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    actual fun getString(key: String): String? {
        return defaults.stringForKey(key)
    }

    actual fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
        defaults.synchronize()
    }
}
