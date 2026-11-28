package com.ugurbuga.followtvmovie.feature.tvshows

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import com.ugurbuga.followtvmovie.core.designsystem.component.EmptyStateView
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvTabBar
import com.ugurbuga.followtvmovie.core.designsystem.component.PosterCard
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.no_saved_tv_shows
import followtvmovie.core.designsystem.generated.resources.to_watch
import followtvmovie.core.designsystem.generated.resources.tv_shows
import followtvmovie.core.designsystem.generated.resources.watched
import org.jetbrains.compose.resources.stringResource

@Composable
fun TvShowsRoute(
    viewModel: TvShowsViewModel,
    onTvShowClick: (Int) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TvShowsScreen(
        state = state,
        onStatusSelected = viewModel::selectStatus,
        onTvShowClick = onTvShowClick,
    )
}

@Composable
fun TvShowsScreen(
    state: TvShowsUiState,
    onStatusSelected: (WatchStatus) -> Unit,
    onTvShowClick: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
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

            // 2 Top Sub-Bars: İzleyeceklerim & İzlediklerim
            FollowTvTabBar(
                tabs = listOf(
                    stringResource(Res.string.to_watch),
                    stringResource(Res.string.watched),
                ),
                selectedTabIndex = if (state.selectedStatus == WatchStatus.WATCH_LATER) 0 else 1,
                onTabSelected = { index ->
                    onStatusSelected(if (index == 0) WatchStatus.WATCH_LATER else WatchStatus.WATCHED)
                },
            )

            Spacer(Modifier.height(16.dp))

            // Items grid or empty state
            if (state.items.isEmpty()) {
                EmptyStateView(
                    title = stringResource(Res.string.no_saved_tv_shows),
                    icon = Icons.Default.Tv,
                )
            } else {
                val gridState = rememberSaveable(state.selectedStatus, saver = LazyGridState.Saver) { LazyGridState() }
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { item ->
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

@Preview(name = "[Screen] [9] [TvShowsScreen] [Light]")
@Composable
fun TvShowsScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        TvShowsScreen(
            state = TvShowsUiState(
                selectedStatus = WatchStatus.WATCH_LATER,
                items = listOf(
                    SavedMediaItem(
                        id = 1,
                        mediaType = MediaType.TV_SHOW,
                        status = WatchStatus.WATCH_LATER,
                        title = "Breaking Bad",
                        posterPath = null,
                        releaseDate = "2008-01-20",
                    ),
                    SavedMediaItem(
                        id = 2,
                        mediaType = MediaType.TV_SHOW,
                        status = WatchStatus.WATCH_LATER,
                        title = "Game of Thrones",
                        posterPath = null,
                        releaseDate = "2011-04-17",
                    ),
                ),
            ),
            onStatusSelected = {},
            onTvShowClick = {},
        )
    }
}

@Preview(name = "[Screen] [9] [TvShowsScreen] [Dark]")
@Composable
fun TvShowsScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        TvShowsScreen(
            state = TvShowsUiState(
                selectedStatus = WatchStatus.WATCH_LATER,
                items = listOf(
                    SavedMediaItem(
                        id = 1,
                        mediaType = MediaType.TV_SHOW,
                        status = WatchStatus.WATCH_LATER,
                        title = "Breaking Bad",
                        posterPath = null,
                        releaseDate = "2008-01-20",
                    ),
                    SavedMediaItem(
                        id = 2,
                        mediaType = MediaType.TV_SHOW,
                        status = WatchStatus.WATCH_LATER,
                        title = "Game of Thrones",
                        posterPath = null,
                        releaseDate = "2011-04-17",
                    ),
                ),
            ),
            onStatusSelected = {},
            onTvShowClick = {},
        )
    }
}

