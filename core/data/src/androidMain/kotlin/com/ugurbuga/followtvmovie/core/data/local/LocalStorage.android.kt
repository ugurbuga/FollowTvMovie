package com.ugurbuga.followtvmovie.core.data.local

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.database.Cursor
import android.net.Uri

class LocalStorageInitProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        context?.let { AppContextHolder.init(it.applicationContext) }
        return true
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}

object AppContextHolder {
    @Volatile
    private var applicationContext: Context? = null

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }

    fun getContext(): Context? = applicationContext
}

actual class LocalStorage {
    private val prefs: SharedPreferences?
        get() = AppContextHolder.getContext()?.getSharedPreferences("follow_tv_movie_prefs", Context.MODE_PRIVATE)

    actual fun getString(key: String): String? {
        return try {
            prefs?.getString(key, null)
        } catch (_: Exception) {
            null
        }
    }

    actual fun putString(key: String, value: String) {
        try {
            prefs?.edit()?.putString(key, value)?.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
