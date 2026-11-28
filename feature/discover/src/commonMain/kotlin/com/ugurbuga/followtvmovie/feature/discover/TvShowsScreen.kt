package com.ugurbuga.followtvmovie.feature.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import com.ugurbuga.followtvmovie.core.designsystem.component.EmptyStateView
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvTabBar
import com.ugurbuga.followtvmovie.core.designsystem.component.PosterCard
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.no_saved_items
import followtvmovie.core.designsystem.generated.resources.no_saved_tv_shows
import followtvmovie.core.designsystem.generated.resources.tv_shows
import followtvmovie.core.designsystem.generated.resources.watch_later
import followtvmovie.core.designsystem.generated.resources.watched
import org.jetbrains.compose.resources.stringResource

@Composable
fun TvShowsRoute(
    viewModel: TvShowsViewModel,
    onTvShowClick: (Int) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TvShowsScreen(
        state = state,
        onTabSelected = viewModel::selectTab,
        onTvShowClick = onTvShowClick,
    )
}

@Composable
fun TvShowsScreen(
    state: TvShowsUiState,
    onTabSelected: (WatchStatus) -> Unit = {},
    onTvShowClick: (Int) -> Unit = {},
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.tv_shows),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            FollowTvTabBar(
                tabs = listOf(
                    stringResource(Res.string.watch_later),
                    stringResource(Res.string.watched),
                ),
                selectedTabIndex = if (state.selectedTab == WatchStatus.WATCH_LATER) 0 else 1,
                onTabSelected = { index ->
                    onTabSelected(if (index == 0) WatchStatus.WATCH_LATER else WatchStatus.WATCHED)
                },
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            val currentList = if (state.selectedTab == WatchStatus.WATCH_LATER) state.watchLaterItems else state.watchedItems

            if (currentList.isEmpty()) {
                EmptyStateView(
                    title = stringResource(Res.string.no_saved_tv_shows),
                    icon = Icons.Default.Tv,
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 130.dp),
                    contentPadding = PaddingValues(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(items = currentList, key = { item -> "${item.mediaType}_${item.id}" }) { item ->
                        PosterCard(
                            title = item.title,
                            subtitle = item.releaseDate?.take(4).orEmpty(),
                            posterPath = item.posterPath,
                            onClick = { onTvShowClick(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "[Screen] [4] [TvShowsScreen] [Light]")
@Composable
fun TvShowsScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        TvShowsScreen(
            state = TvShowsUiState(
                selectedTab = WatchStatus.WATCH_LATER,
                watchLaterItems = listOf(
                    SavedMediaItem(id = 1, mediaType = MediaType.TV_SHOW, status = WatchStatus.WATCH_LATER, title = "Breaking Bad", posterPath = null, releaseDate = "2008"),
                ),
            ),
        )
    }
}

@Preview(name = "[Screen] [4] [TvShowsScreen] [Dark]")
@Composable
fun TvShowsScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        TvShowsScreen(
            state = TvShowsUiState(
                selectedTab = WatchStatus.WATCHED,
                watchedItems = listOf(
                    SavedMediaItem(id = 1, mediaType = MediaType.TV_SHOW, status = WatchStatus.WATCHED, title = "Breaking Bad", posterPath = null, releaseDate = "2008"),
                ),
            ),
        )
    }
}
