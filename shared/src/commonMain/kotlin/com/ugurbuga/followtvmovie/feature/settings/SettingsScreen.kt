package com.ugurbuga.followtvmovie.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvBackButton
import com.ugurbuga.followtvmovie.core.designsystem.component.noRippleClickable
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.common.isDebug
import com.ugurbuga.followtvmovie.core.domain.settings.AppTabId
import com.ugurbuga.followtvmovie.core.domain.settings.LanguageMode
import com.ugurbuga.inspecto.Inspecto
import com.ugurbuga.previo.runtime.Previo
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.dark
import followtvmovie.core.designsystem.generated.resources.discover
import followtvmovie.core.designsystem.generated.resources.english
import followtvmovie.core.designsystem.generated.resources.french
import followtvmovie.core.designsystem.generated.resources.german
import followtvmovie.core.designsystem.generated.resources.initial_tab_selection
import followtvmovie.core.designsystem.generated.resources.japanese
import followtvmovie.core.designsystem.generated.resources.language
import followtvmovie.core.designsystem.generated.resources.light
import followtvmovie.core.designsystem.generated.resources.movies
import followtvmovie.core.designsystem.generated.resources.persons
import followtvmovie.core.designsystem.generated.resources.reset_defaults
import followtvmovie.core.designsystem.generated.resources.reset_defaults_desc
import followtvmovie.core.designsystem.generated.resources.settings
import followtvmovie.core.designsystem.generated.resources.soon
import followtvmovie.core.designsystem.generated.resources.spanish
import followtvmovie.core.designsystem.generated.resources.system
import followtvmovie.core.designsystem.generated.resources.tab_order_selection
import followtvmovie.core.designsystem.generated.resources.theme
import followtvmovie.core.designsystem.generated.resources.turkish
import followtvmovie.core.designsystem.generated.resources.tv_shows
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
        onReorderTabs = viewModel::setTabOrder,
        onInitialTabSelect = viewModel::setInitialTab,
        onResetDefaults = viewModel::resetToDefaults,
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
    onReorderTabs: (List<AppTabId>) -> Unit = {},
    onInitialTabSelect: (AppTabId) -> Unit = {},
    onResetDefaults: () -> Unit = {},
    onInspectoClick: () -> Unit = {},
    onPrevioClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var draggingTabId by remember { mutableStateOf<AppTabId?>(null) }
    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp),
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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

                IconButton(
                    onClick = onResetDefaults,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(Res.string.reset_defaults),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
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

            // Language Setting Section (without System option)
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

            // Tab Order & Initial Tab Selection Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.tab_order_selection),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(Res.string.initial_tab_selection),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                ReorderableTabList(
                    tabOrder = state.tabOrder,
                    initialTab = state.initialTab,
                    draggingTabId = draggingTabId,
                    onDragStart = { tabId -> draggingTabId = tabId },
                    onDragEnd = { draggingTabId = null },
                    onReorderTabs = onReorderTabs,
                    onInitialTabSelect = onInitialTabSelect,
                )
            }

            Spacer(Modifier.height(16.dp))

            // Reset Defaults Card Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.reset_defaults),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(Res.string.reset_defaults_desc),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onResetDefaults,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPink,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = stringResource(Res.string.reset_defaults),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Developer Tools (Inspecto & Previo) Section
            if (isDebug()) {
                Spacer(Modifier.height(16.dp))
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
}

@Composable
fun ReorderableTabList(
    tabOrder: List<AppTabId>,
    initialTab: AppTabId,
    draggingTabId: AppTabId?,
    onDragStart: (AppTabId) -> Unit,
    onDragEnd: () -> Unit,
    onReorderTabs: (List<AppTabId>) -> Unit,
    onInitialTabSelect: (AppTabId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var localTabOrder by remember(tabOrder) { mutableStateOf(tabOrder) }
    var dragVisualOffsetY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(with(density) { 50.dp.toPx() }) }
    val spacingPx = with(density) { 8.dp.toPx() }
    val slotHeightPx = itemHeightPx + spacingPx

    val currentTabOrder by rememberUpdatedState(localTabOrder)
    val currentOnReorderTabs by rememberUpdatedState(onReorderTabs)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    LaunchedEffect(tabOrder) {
        if (draggingTabId == null) {
            localTabOrder = tabOrder
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        currentTabOrder.forEachIndexed { index, tabId ->
            key(tabId) {
                val isBeingDragged = draggingTabId == tabId
                val isInitialTab = tabId == initialTab

                ReorderableTabCard(
                    index = index,
                    tabId = tabId,
                    isInitialTab = isInitialTab,
                    isBeingDragged = isBeingDragged,
                    dragOffsetY = if (isBeingDragged) dragVisualOffsetY else 0f,
                    onInitialTabSelect = { onInitialTabSelect(tabId) },
                    onDragStart = {
                        currentOnDragStart(tabId)
                        dragVisualOffsetY = 0f
                    },
                    onDragDelta = { deltaY ->
                        dragVisualOffsetY += deltaY

                        val currentPos = currentTabOrder.indexOf(tabId)
                        if (currentPos != -1 && slotHeightPx > 0) {
                            val threshold = slotHeightPx * 0.5f

                            if (dragVisualOffsetY > threshold && currentPos < currentTabOrder.size - 1) {
                                val targetPos = currentPos + 1
                                val updatedList = currentTabOrder.toMutableList()
                                val item = updatedList.removeAt(currentPos)
                                updatedList.add(targetPos, item)
                                localTabOrder = updatedList
                                dragVisualOffsetY -= slotHeightPx
                                currentOnReorderTabs(updatedList)
                            } else if (dragVisualOffsetY < -threshold && currentPos > 0) {
                                val targetPos = currentPos - 1
                                val updatedList = currentTabOrder.toMutableList()
                                val item = updatedList.removeAt(currentPos)
                                updatedList.add(targetPos, item)
                                localTabOrder = updatedList
                                dragVisualOffsetY += slotHeightPx
                                currentOnReorderTabs(updatedList)
                            }
                        }
                    },
                    onDragEnd = {
                        val finalOrder = currentTabOrder
                        dragVisualOffsetY = 0f
                        currentOnDragEnd()
                        currentOnReorderTabs(finalOrder)
                    },
                    onPositioned = { heightPx ->
                        if (heightPx > 0) {
                            itemHeightPx = heightPx
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun ReorderableTabCard(
    index: Int,
    tabId: AppTabId,
    isInitialTab: Boolean = false,
    isBeingDragged: Boolean = false,
    dragOffsetY: Float = 0f,
    onInitialTabSelect: () -> Unit = {},
    onDragStart: () -> Unit = {},
    onDragDelta: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onPositioned: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val (icon, labelRes) = when (tabId) {
        AppTabId.DISCOVER -> Icons.Default.Explore to Res.string.discover
        AppTabId.TV_SHOWS -> Icons.Default.Tv to Res.string.tv_shows
        AppTabId.MOVIES -> Icons.Default.Movie to Res.string.movies
        AppTabId.PERSONS -> Icons.Default.Person to Res.string.persons
        AppTabId.SOON -> Icons.Default.DateRange to Res.string.soon
    }

    val cardColor = if (isBeingDragged) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val borderColor = if (isBeingDragged) AccentPink else if (isInitialTab) AccentPink.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)

    Surface(
        color = cardColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isBeingDragged || isInitialTab) 2.dp else 1.dp, borderColor),
        shadowElevation = if (isBeingDragged) 8.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isBeingDragged) 10f else 0f)
            .graphicsLayer {
                translationY = if (isBeingDragged) dragOffsetY else 0f
            }
            .onGloballyPositioned { coordinates ->
                onPositioned(coordinates.size.height.toFloat())
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .pointerInput(tabId) {
                            detectDragGestures(
                                onDragStart = { _ ->
                                    onDragStart()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount.y)
                                },
                                onDragEnd = {
                                    onDragEnd()
                                },
                                onDragCancel = {
                                    onDragEnd()
                                },
                            )
                        },
                ) {
                    Icon(
                        imageVector = Icons.Filled.DragHandle,
                        contentDescription = "Drag Handle",
                        tint = if (isBeingDragged) AccentPink else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp),
                    )
                }

                Icon(
                    imageVector = icon,
                    contentDescription = stringResource(labelRes),
                    tint = AccentPink,
                    modifier = Modifier.size(20.dp),
                )

                Text(
                    text = "${index + 1}. " + stringResource(labelRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isBeingDragged) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                )
            }

            Surface(
                onClick = onInitialTabSelect,
                color = if (isInitialTab) AccentPink else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (isInitialTab) AccentPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                ),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Açılış Sekmesi Yap",
                        tint = if (isInitialTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp),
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
            onReorderTabs = {},
            onInitialTabSelect = {},
            onResetDefaults = {},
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
            onReorderTabs = {},
            onInitialTabSelect = {},
            onResetDefaults = {},
            onInspectoClick = {},
            onPrevioClick = {},
        )
    }
}
