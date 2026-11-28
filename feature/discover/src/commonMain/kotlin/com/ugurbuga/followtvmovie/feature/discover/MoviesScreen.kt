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
import androidx.compose.material.icons.filled.Movie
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
import followtvmovie.core.designsystem.generated.resources.movies
import followtvmovie.core.designsystem.generated.resources.no_saved_items
import followtvmovie.core.designsystem.generated.resources.no_saved_movies
import followtvmovie.core.designsystem.generated.resources.watch_later
import followtvmovie.core.designsystem.generated.resources.watched
import org.jetbrains.compose.resources.stringResource

@Composable
fun MoviesRoute(
    viewModel: MoviesViewModel,
    onMovieClick: (Int) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MoviesScreen(
        state = state,
        onTabSelected = viewModel::selectTab,
        onMovieClick = onMovieClick,
    )
}

@Composable
fun MoviesScreen(
    state: MoviesUiState,
    onTabSelected: (WatchStatus) -> Unit = {},
    onMovieClick: (Int) -> Unit = {},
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
                    text = stringResource(Res.string.movies),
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
                    title = stringResource(Res.string.no_saved_movies),
                    icon = Icons.Default.Movie,
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 130.dp),
                    contentPadding = PaddingValues(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(currentList, key = { item: SavedMediaItem -> "${item.mediaType}_${item.id}" }) { item ->
                        PosterCard(
                            title = item.title,
                            subtitle = item.releaseDate?.take(4).orEmpty(),
                            posterPath = item.posterPath,
                            onClick = { onMovieClick(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "[Screen] [3] [MoviesScreen] [Light]")
@Composable
fun MoviesScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        MoviesScreen(
            state = MoviesUiState(
                selectedTab = WatchStatus.WATCH_LATER,
                watchLaterItems = listOf(
                    SavedMediaItem(id = 1, mediaType = MediaType.MOVIE, status = WatchStatus.WATCH_LATER, title = "Inception", posterPath = null, releaseDate = "2010"),
                ),
            ),
        )
    }
}

@Preview(name = "[Screen] [3] [MoviesScreen] [Dark]")
@Composable
fun MoviesScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        MoviesScreen(
            state = MoviesUiState(
                selectedTab = WatchStatus.WATCHED,
                watchedItems = listOf(
                    SavedMediaItem(id = 1, mediaType = MediaType.MOVIE, status = WatchStatus.WATCHED, title = "The Dark Knight", posterPath = null, releaseDate = "2008"),
                ),
            ),
        )
    }
}
