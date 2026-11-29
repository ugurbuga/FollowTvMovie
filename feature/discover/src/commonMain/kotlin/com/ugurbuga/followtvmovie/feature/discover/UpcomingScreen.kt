package com.ugurbuga.followtvmovie.feature.discover

import com.ugurbuga.followtvmovie.core.designsystem.component.noRippleClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import com.ugurbuga.followtvmovie.core.designsystem.component.TvLoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.component.PosterCard
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.no_titles_available
import followtvmovie.core.designsystem.generated.resources.try_again
import followtvmovie.core.designsystem.generated.resources.upcoming
import org.jetbrains.compose.resources.stringResource

@Composable
fun UpcomingRoute(
    viewModel: UpcomingViewModel,
    onMovieClick: (Int) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    UpcomingScreen(
        state = state,
        onMovieClick = onMovieClick,
        onRetry = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
    )
}

@Composable
fun UpcomingScreen(
    state: UpcomingUiState,
    onMovieClick: (Int) -> Unit = {},
    onRetry: () -> Unit = {},
    onLoadMore: () -> Unit = {},
) {
    val gridState = rememberLazyGridState()

    LaunchedEffect(gridState) {
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            Pair(totalItems, lastVisibleIndex)
        }.collect { (totalItems, lastVisibleIndex) ->
            if (totalItems > 0 && totalItems - lastVisibleIndex <= 6) {
                onLoadMore()
            }
        }
    }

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
                    text = stringResource(Res.string.upcoming),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TvLoadingIndicator()
                }
                state.errorMessage != null -> Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(state.errorMessage, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(Res.string.try_again),
                        color = AccentPink,
                        modifier = Modifier.noRippleClickable(onClick = onRetry).padding(10.dp),
                    )
                }
                state.movies.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.no_titles_available),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    )
                }
                else -> LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = 130.dp),
                    contentPadding = PaddingValues(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.movies, key = Movie::id) { movie ->
                        PosterCard(
                            title = movie.title,
                            subtitle = movie.releaseDate?.take(4).orEmpty(),
                            posterPath = movie.posterPath,
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "[Screen] [6] [UpcomingScreen] [Light]")
@Composable
fun UpcomingScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        UpcomingScreen(
            state = UpcomingUiState(
                isLoading = false,
                movies = listOf(
                    Movie(id = 1, title = "Avatar 3", releaseDate = "2025-12-19", posterPath = null),
                ),
            ),
        )
    }
}

@Preview(name = "[Screen] [6] [UpcomingScreen] [Dark]")
@Composable
fun UpcomingScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        UpcomingScreen(
            state = UpcomingUiState(
                isLoading = false,
                movies = listOf(
                    Movie(id = 1, title = "Avatar 3", releaseDate = "2025-12-19", posterPath = null),
                ),
            ),
        )
    }
}
