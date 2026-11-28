package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink

@Composable
fun FollowTvTabBar(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    PrimaryTabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = AccentPink,
        modifier = modifier.fillMaxWidth(),
        indicator = {
            TabRowDefaults.PrimaryIndicator(
                modifier = Modifier.tabIndicatorOffset(selectedTabIndex),
                color = AccentPink,
                height = 3.dp,
            )
        },
        divider = {},
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = selectedTabIndex == index
            Tab(
                selected = selected,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = title,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 16.sp,
                        color = if (selected) AccentPink else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    )
                },
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "[Component] [5] [FollowTvTabBar] [Light]")
@Composable
fun FollowTvTabBarLightPreview() {
    com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme(
        themeMode = com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode.LIGHT,
    ) {
        FollowTvTabBar(
            tabs = listOf("To Watch", "Watched"),
            selectedTabIndex = 0,
            onTabSelected = {},
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "[Component] [5] [FollowTvTabBar] [Dark]")
@Composable
fun FollowTvTabBarDarkPreview() {
    com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme(
        themeMode = com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode.DARK,
    ) {
        FollowTvTabBar(
            tabs = listOf("To Watch", "Watched"),
            selectedTabIndex = 0,
            onTabSelected = {},
        )
    }
}
