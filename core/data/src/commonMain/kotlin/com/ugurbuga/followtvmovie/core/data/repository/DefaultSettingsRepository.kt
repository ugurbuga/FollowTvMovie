package com.ugurbuga.followtvmovie.core.data.repository

import com.ugurbuga.followtvmovie.core.data.local.LocalStorage
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.followtvmovie.core.domain.settings.SettingsRepository

class DefaultSettingsRepository(
    private val localStorage: LocalStorage = LocalStorage(),
) : SettingsRepository {

    private val keyTheme = "app_theme_mode_v1"
    private val keyLanguage = "app_language_mode_v1"

    override fun getThemeMode(): String {
        return localStorage.getString(keyTheme) ?: "SYSTEM"
    }

    override fun setThemeMode(mode: String) {
        localStorage.putString(keyTheme, mode)
    }

    override fun getLanguageMode(): LanguageMode {
        val code = localStorage.getString(keyLanguage)
        return LanguageMode.fromCode(code)
    }

    override fun setLanguageMode(mode: LanguageMode) {
        localStorage.putString(keyLanguage, mode.code)
    }
}
