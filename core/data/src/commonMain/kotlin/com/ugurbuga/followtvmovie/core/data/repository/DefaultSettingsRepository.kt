package com.ugurbuga.followtvmovie.core.data.repository

import com.ugurbuga.followtvmovie.core.data.local.LocalStorage
import com.ugurbuga.followtvmovie.core.data.local.getDeviceLanguage
import com.ugurbuga.followtvmovie.core.domain.settings.AppTabId
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.followtvmovie.core.domain.settings.SettingsRepository

class DefaultSettingsRepository(
    private val localStorage: LocalStorage = LocalStorage(),
) : SettingsRepository {

    private val keyTheme = "app_theme_mode_v1"
    private val keyLanguage = "app_language_mode_v1"
    private val keyTabOrder = "app_tab_order_v1"
    private val keyInitialTab = "app_initial_tab_v1"

    private val defaultOrder = listOf(
        AppTabId.DISCOVER,
        AppTabId.TV_SHOWS,
        AppTabId.MOVIES,
        AppTabId.PERSONS,
        AppTabId.SOON,
    )

    override fun getThemeMode(): String {
        return localStorage.getString(keyTheme) ?: "SYSTEM"
    }

    override fun setThemeMode(mode: String) {
        localStorage.putString(keyTheme, mode)
    }

    override fun getLanguageMode(): LanguageMode {
        val code = localStorage.getString(keyLanguage)
        if (code == null) {
            val deviceLang = getDeviceLanguage()
            return LanguageMode.fromCode(deviceLang)
        }
        return LanguageMode.fromCode(code)
    }

    override fun setLanguageMode(mode: LanguageMode) {
        localStorage.putString(keyLanguage, mode.code)
    }

    override fun getTabOrder(): List<AppTabId> {
        val raw = localStorage.getString(keyTabOrder) ?: return defaultOrder
        val parsed = raw.split(",").mapNotNull { name ->
            try { AppTabId.valueOf(name.trim()) } catch (_: Exception) { null }
        }
        val missing = AppTabId.entries.filter { it !in parsed }
        return parsed + missing
    }

    override fun setTabOrder(order: List<AppTabId>) {
        val stringified = order.joinToString(",") { it.name }
        localStorage.putString(keyTabOrder, stringified)
    }

    override fun getInitialTab(): AppTabId {
        val raw = localStorage.getString(keyInitialTab) ?: return AppTabId.DISCOVER
        return try { AppTabId.valueOf(raw) } catch (_: Exception) { AppTabId.DISCOVER }
    }

    override fun setInitialTab(tab: AppTabId) {
        localStorage.putString(keyInitialTab, tab.name)
    }

    override fun resetToDefaults() {
        setThemeMode("SYSTEM")
        val defaultLang = LanguageMode.fromCode(getDeviceLanguage())
        setLanguageMode(defaultLang)
        setTabOrder(defaultOrder)
        setInitialTab(AppTabId.DISCOVER)
    }
}
