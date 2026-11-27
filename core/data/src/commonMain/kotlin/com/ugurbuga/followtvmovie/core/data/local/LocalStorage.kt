package com.ugurbuga.followtvmovie.core.data.local

expect class LocalStorage() {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}
