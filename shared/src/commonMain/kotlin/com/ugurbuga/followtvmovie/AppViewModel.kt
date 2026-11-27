package com.ugurbuga.followtvmovie

import androidx.lifecycle.ViewModel
import com.ugurbuga.followtvmovie.core.data.local.applyPlatformLanguage
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.followtvmovie.core.domain.settings.SettingsRepository
import com.ugurbuga.followtvmovie.navigation.AppScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppUiState(
    val backStack: List<AppScreen> = listOf(AppScreen.Discover),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageMode: LanguageMode = LanguageMode.SYSTEM,
) {
    val currentScreen: AppScreen
        get() = backStack.lastOrNull() ?: AppScreen.Discover

    val activeBottomTab: AppScreen
        get() = backStack.lastOrNull { screen ->
            screen is AppScreen.Discover ||
                    screen is AppScreen.TvShows ||
                    screen is AppScreen.Movies ||
                    screen is AppScreen.Persons ||
                    screen is AppScreen.Soon
        } ?: AppScreen.Discover

    val isBottomBarVisible: Boolean
        get() = currentScreen is AppScreen.Discover ||
                currentScreen is AppScreen.TvShows ||
                currentScreen is AppScreen.Movies ||
                currentScreen is AppScreen.Persons ||
                currentScreen is AppScreen.Soon

    val canGoBack: Boolean
        get() = backStack.size > 1
}

class AppViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _uiState: MutableStateFlow<AppUiState>

    init {
        val initialTheme = try {
            ThemeMode.valueOf(settingsRepository.getThemeMode())
        } catch (_: Exception) {
            ThemeMode.SYSTEM
        }
        val initialLanguage = settingsRepository.getLanguageMode()

        applyPlatformLanguage(if (initialLanguage == LanguageMode.SYSTEM) null else initialLanguage.code)

        _uiState = MutableStateFlow(
            AppUiState(
                themeMode = initialTheme,
                languageMode = initialLanguage,
            )
        )
    }

    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppScreen) {
        _uiState.update { state ->
            if (state.currentScreen == tab) {
                state
            } else if (state.backStack.contains(tab)) {
                val index = state.backStack.indexOf(tab)
                state.copy(backStack = state.backStack.take(index + 1))
            } else {
                state.copy(backStack = listOf(tab))
            }
        }
    }

    private fun navigateTo(screen: AppScreen) {
        _uiState.update { state ->
            if (state.currentScreen == screen) {
                state
            } else {
                state.copy(backStack = state.backStack + screen)
            }
        }
    }

    fun navigateBack(): Boolean {
        var handled = false
        _uiState.update { state ->
            if (state.backStack.size > 1) {
                handled = true
                state.copy(backStack = state.backStack.dropLast(1))
            } else {
                state
            }
        }
        return handled
    }

    fun selectMovie(movieId: Int) {
        navigateTo(AppScreen.MovieDetail(movieId))
    }

    fun selectTvShow(tvId: Int) {
        navigateTo(AppScreen.TvShowDetail(tvId))
    }

    fun selectPerson(personId: Int) {
        navigateTo(AppScreen.PersonDetail(personId))
    }

    fun selectVideo(videoKey: String) {
        navigateTo(AppScreen.VideoPlayer(videoKey))
    }

    fun selectImages(imageUrls: List<String>, index: Int) {
        navigateTo(AppScreen.ImageViewer(imageUrls, index))
    }

    fun openSettings() {
        navigateTo(AppScreen.Settings)
    }

    fun openSearch() {
        navigateTo(AppScreen.Search)
    }

    fun closeSettings() {
        navigateBack()
    }

    fun updateThemeMode(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode.name)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun updateLanguageMode(mode: LanguageMode) {
        settingsRepository.setLanguageMode(mode)
        applyPlatformLanguage(if (mode == LanguageMode.SYSTEM) null else mode.code)
        _uiState.update { it.copy(languageMode = mode) }
    }
}
