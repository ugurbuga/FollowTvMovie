package com.ugurbuga.followtvmovie.feature.settings

import androidx.lifecycle.ViewModel
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.settings.AppTabId
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.followtvmovie.core.domain.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val onThemeChanged: (ThemeMode) -> Unit = {},
    private val onLanguageChanged: (LanguageMode) -> Unit = {},
    private val onTabOrderChanged: (List<AppTabId>) -> Unit = {},
    private val onInitialTabChanged: (AppTabId) -> Unit = {},
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            selectedThemeMode = try {
                ThemeMode.valueOf(settingsRepository.getThemeMode())
            } catch (_: Exception) {
                ThemeMode.SYSTEM
            },
            selectedLanguageMode = settingsRepository.getLanguageMode(),
            tabOrder = settingsRepository.getTabOrder(),
            initialTab = settingsRepository.getInitialTab(),
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun selectThemeMode(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode.name)
        _uiState.update { it.copy(selectedThemeMode = mode) }
        onThemeChanged(mode)
    }

    fun selectLanguageMode(mode: LanguageMode) {
        settingsRepository.setLanguageMode(mode)
        _uiState.update { it.copy(selectedLanguageMode = mode) }
        onLanguageChanged(mode)
    }

    fun setTabOrder(order: List<AppTabId>) {
        settingsRepository.setTabOrder(order)
        _uiState.update { it.copy(tabOrder = order) }
        onTabOrderChanged(order)
    }

    fun setInitialTab(tab: AppTabId) {
        settingsRepository.setInitialTab(tab)
        _uiState.update { it.copy(initialTab = tab) }
        onInitialTabChanged(tab)
    }

    fun resetToDefaults() {
        settingsRepository.resetToDefaults()
        val defaultState = SettingsUiState(
            selectedThemeMode = ThemeMode.SYSTEM,
            selectedLanguageMode = LanguageMode.ENGLISH,
            tabOrder = listOf(
                AppTabId.DISCOVER,
                AppTabId.TV_SHOWS,
                AppTabId.MOVIES,
                AppTabId.PERSONS,
                AppTabId.SOON,
            ),
            initialTab = AppTabId.DISCOVER,
        )
        _uiState.value = defaultState
        onThemeChanged(ThemeMode.SYSTEM)
        onLanguageChanged(LanguageMode.ENGLISH)
        onTabOrderChanged(defaultState.tabOrder)
        onInitialTabChanged(AppTabId.DISCOVER)
    }
}
