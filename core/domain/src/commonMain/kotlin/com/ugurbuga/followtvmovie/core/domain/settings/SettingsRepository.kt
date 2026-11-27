package com.ugurbuga.followtvmovie.core.domain.settings

interface SettingsRepository {
    fun getThemeMode(): String
    fun setThemeMode(mode: String)
    fun getLanguageMode(): LanguageMode
    fun setLanguageMode(mode: LanguageMode)
}
