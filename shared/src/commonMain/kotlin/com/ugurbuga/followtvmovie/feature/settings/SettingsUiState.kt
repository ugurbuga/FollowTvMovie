package com.ugurbuga.followtvmovie.feature.settings

import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.settings.AppTabId
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode

data class SettingsUiState(
    val selectedThemeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedLanguageMode: LanguageMode = LanguageMode.ENGLISH,
    val tabOrder: List<AppTabId> = listOf(
        AppTabId.DISCOVER,
        AppTabId.TV_SHOWS,
        AppTabId.MOVIES,
        AppTabId.PERSONS,
        AppTabId.SOON,
    ),
    val initialTab: AppTabId = AppTabId.DISCOVER,
)
