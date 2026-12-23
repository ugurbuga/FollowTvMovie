package com.ugurbuga.followtvmovie.core.domain.settings

interface SettingsRepository {
    fun getThemeMode(): String
    fun setThemeMode(mode: String)
    fun getLanguageMode(): LanguageMode
    fun setLanguageMode(mode: LanguageMode)
    fun getTabOrder(): List<AppTabId>
    fun setTabOrder(order: List<AppTabId>)
    fun getInitialTab(): AppTabId
    fun setInitialTab(tab: AppTabId)
    fun resetToDefaults()
}
