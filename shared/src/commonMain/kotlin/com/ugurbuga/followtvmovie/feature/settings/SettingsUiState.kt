package com.ugurbuga.followtvmovie.feature.settings

import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode

data class SettingsUiState(
    val selectedThemeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedLanguageMode: LanguageMode = LanguageMode.SYSTEM,
)
