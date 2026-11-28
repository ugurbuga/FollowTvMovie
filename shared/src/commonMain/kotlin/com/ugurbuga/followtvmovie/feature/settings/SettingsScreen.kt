package com.ugurbuga.followtvmovie.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvBackButton
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.inspecto.Inspecto
import com.ugurbuga.previo.runtime.Previo
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.dark
import followtvmovie.core.designsystem.generated.resources.english
import followtvmovie.core.designsystem.generated.resources.french
import followtvmovie.core.designsystem.generated.resources.german
import followtvmovie.core.designsystem.generated.resources.japanese
import followtvmovie.core.designsystem.generated.resources.language
import followtvmovie.core.designsystem.generated.resources.light
import followtvmovie.core.designsystem.generated.resources.settings
import followtvmovie.core.designsystem.generated.resources.spanish
import followtvmovie.core.designsystem.generated.resources.system
import followtvmovie.core.designsystem.generated.resources.theme
import followtvmovie.core.designsystem.generated.resources.turkish
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    onBackClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onBackClick = onBackClick,
        onSelectThemeMode = viewModel::selectThemeMode,
        onSelectLanguageMode = viewModel::selectLanguageMode,
        onInspectoClick = Inspecto::launch,
        onPrevioClick = Previo::launch,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBackClick: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectLanguageMode: (LanguageMode) -> Unit,
    onInspectoClick: () -> Unit = {},
    onPrevioClick: () -> Unit = {},
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FollowTvBackButton(
                    onClick = onBackClick,
                    containerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
                    contentColor = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(Res.string.settings),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp),
                )
            }

            Spacer(Modifier.height(8.dp))

            // Theme Setting Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.theme),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SettingFilterChip(
                        label = stringResource(Res.string.system),
                        selected = state.selectedThemeMode == ThemeMode.SYSTEM,
                        onClick = { onSelectThemeMode(ThemeMode.SYSTEM) },
                    )
                    SettingFilterChip(
                        label = stringResource(Res.string.light),
                        selected = state.selectedThemeMode == ThemeMode.LIGHT,
                        onClick = { onSelectThemeMode(ThemeMode.LIGHT) },
                    )
                    SettingFilterChip(
                        label = stringResource(Res.string.dark),
                        selected = state.selectedThemeMode == ThemeMode.DARK,
                        onClick = { onSelectThemeMode(ThemeMode.DARK) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Language Setting Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.language),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SettingFilterChip(
                        label = "🌐 " + stringResource(Res.string.system),
                        selected = state.selectedLanguageMode == LanguageMode.SYSTEM,
                        onClick = { onSelectLanguageMode(LanguageMode.SYSTEM) },
                    )
                    SettingFilterChip(
                        label = "🇬🇧 " + stringResource(Res.string.english),
                        selected = state.selectedLanguageMode == LanguageMode.ENGLISH,
                        onClick = { onSelectLanguageMode(LanguageMode.ENGLISH) },
                    )
                    SettingFilterChip(
                        label = "🇹🇷 " + stringResource(Res.string.turkish),
                        selected = state.selectedLanguageMode == LanguageMode.TURKISH,
                        onClick = { onSelectLanguageMode(LanguageMode.TURKISH) },
                    )
                    SettingFilterChip(
                        label = "🇪🇸 " + stringResource(Res.string.spanish),
                        selected = state.selectedLanguageMode == LanguageMode.SPANISH,
                        onClick = { onSelectLanguageMode(LanguageMode.SPANISH) },
                    )
                    SettingFilterChip(
                        label = "🇩🇪 " + stringResource(Res.string.german),
                        selected = state.selectedLanguageMode == LanguageMode.GERMAN,
                        onClick = { onSelectLanguageMode(LanguageMode.GERMAN) },
                    )
                    SettingFilterChip(
                        label = "🇫🇷 " + stringResource(Res.string.french),
                        selected = state.selectedLanguageMode == LanguageMode.FRENCH,
                        onClick = { onSelectLanguageMode(LanguageMode.FRENCH) },
                    )
                    SettingFilterChip(
                        label = "🇯🇵 " + stringResource(Res.string.japanese),
                        selected = state.selectedLanguageMode == LanguageMode.JAPANESE,
                        onClick = { onSelectLanguageMode(LanguageMode.JAPANESE) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Developer Tools (Inspecto & Previo) Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                Text(
                    text = "Developer Tools (Inspecto & Previo)",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SettingFilterChip(
                        label = "🔍 Inspecto",
                        selected = false,
                        onClick = onInspectoClick,
                    )
                    SettingFilterChip(
                        label = "🎨 Previo",
                        selected = false,
                        onClick = onPrevioClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = AccentPink.copy(alpha = 0.2f),
            selectedLabelColor = AccentPink,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
            selectedBorderColor = AccentPink,
        ),
    )
}

@Preview(name = "[Screen] [11] [SettingsScreen] [Light]")
@Composable
fun SettingsScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        SettingsScreen(
            state = SettingsUiState(
                selectedThemeMode = ThemeMode.LIGHT,
                selectedLanguageMode = LanguageMode.TURKISH,
            ),
            onBackClick = {},
            onSelectThemeMode = {},
            onSelectLanguageMode = {},
            onInspectoClick = {},
            onPrevioClick = {},
        )
    }
}

@Preview(name = "[Screen] [11] [SettingsScreen] [Dark]")
@Composable
fun SettingsScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        SettingsScreen(
            state = SettingsUiState(
                selectedThemeMode = ThemeMode.DARK,
                selectedLanguageMode = LanguageMode.ENGLISH,
            ),
            onBackClick = {},
            onSelectThemeMode = {},
            onSelectLanguageMode = {},
            onInspectoClick = {},
            onPrevioClick = {},
        )
    }
}
