package com.ugurbuga.followtvmovie.feature.discover

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import com.ugurbuga.followtvmovie.core.designsystem.component.noRippleClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.component.PosterCard
import com.ugurbuga.followtvmovie.core.designsystem.component.TvLoadingIndicator
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.discover
import followtvmovie.core.designsystem.generated.resources.no_titles_available
import followtvmovie.core.designsystem.generated.resources.popular_movies
import followtvmovie.core.designsystem.generated.resources.popular_tv_shows
import followtvmovie.core.designsystem.generated.resources.search
import followtvmovie.core.designsystem.generated.resources.settings
import followtvmovie.core.designsystem.generated.resources.try_again
import followtvmovie.core.designsystem.generated.resources.upcoming_movies
import org.jetbrains.compose.resources.stringResource

@Composable
fun DiscoverRoute(
    viewModel: DiscoverViewModel,
    onMovieClick: (Movie) -> Unit = {},
    onTvShowClick: (TvShow) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DiscoverScreen(
        state = state,
        onRetry = viewModel::refresh,
        onMovieClick = onMovieClick,
        onTvShowClick = onTvShowClick,
        onSettingsClick = onSettingsClick,
        onSearchClick = onSearchClick,
        onLoadMoreMovies = viewModel::loadMoreMovies,
        onLoadMoreUpcoming = viewModel::loadMoreUpcoming,
        onLoadMoreTvShows = viewModel::loadMoreTvShows,
    )
}

@Composable
fun DiscoverScreen(
    state: DiscoverUiState,
    onRetry: () -> Unit = {},
    onMovieClick: (Movie) -> Unit = {},
    onTvShowClick: (TvShow) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onLoadMoreMovies: () -> Unit = {},
    onLoadMoreUpcoming: () -> Unit = {},
    onLoadMoreTvShows: () -> Unit = {},
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DiscoverTopBar(
                onSettingsClick = onSettingsClick,
                onSearchClick = onSearchClick,
            )
            when {
                state.isLoading -> LoadingContent()
                state.errorMessage != null -> ErrorContent(state.errorMessage, onRetry)
                else -> {
                    val mainListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
                    LazyColumn(
                        state = mainListState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                    item {
                        ContentSection(
                            title = stringResource(Res.string.popular_movies),
                            movies = state.movies,
                            isLoadingMore = state.isLoadingMoreMovies,
                            onMovieClick = onMovieClick,
                            onLoadMore = onLoadMoreMovies,
                        )
                    }
                    item {
                        ContentSection(
                            title = stringResource(Res.string.upcoming_movies),
                            movies = state.upcomingMovies,
                            isLoadingMore = state.isLoadingMoreUpcoming,
                            onMovieClick = onMovieClick,
                            onLoadMore = onLoadMoreUpcoming,
                        )
                    }
                    item {
                        ContentSection(
                            title = stringResource(Res.string.popular_tv_shows),
                            tvShows = state.tvShows,
                            isLoadingMore = state.isLoadingMoreTv,
                            onTvShowClick = onTvShowClick,
                            onLoadMore = onLoadMoreTvShows,
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverTopBar(
    onSettingsClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.discover),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(Res.string.search),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(24.dp)
                    .noRippleClickable(onClick = onSearchClick),
            )
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(Res.string.settings),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(24.dp)
                    .noRippleClickable(onClick = onSettingsClick),
            )
        }
    }
}

@Composable
private fun ContentSection(
    title: String,
    movies: List<Movie> = emptyList(),
    tvShows: List<TvShow> = emptyList(),
    isLoadingMore: Boolean = false,
    onMovieClick: (Movie) -> Unit = {},
    onTvShowClick: (TvShow) -> Unit = {},
    onLoadMore: () -> Unit = {},
) {
    val listState = rememberSaveable(title, saver = LazyListState.Saver) {
        LazyListState()
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val totalItemsCount = layoutInfo.totalItemsCount
            val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            Pair(totalItemsCount, lastVisibleItemIndex)
        }.collect { (totalItemsCount, lastVisibleItemIndex) ->
            if (totalItemsCount > 0 && totalItemsCount - lastVisibleItemIndex <= 5) {
                onLoadMore()
            }
        }
    }

    Column {
        Text(
            text = title,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        when {
            movies.isNotEmpty() -> LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(movies, key = { it.id }) { movie ->
                    PosterCard(
                        title = movie.title,
                        subtitle = movie.releaseDate?.take(4).orEmpty(),
                        posterPath = movie.posterPath,
                        onClick = { onMovieClick(movie) },
                    )
                }
                if (isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier.size(width = 70.dp, height = 210.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            TvLoadingIndicator(size = 40.dp, iconSize = 20.dp)
                        }
                    }
                }
            }
            tvShows.isNotEmpty() -> LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(tvShows, key = { it.id }) { show ->
                    PosterCard(
                        title = show.name,
                        subtitle = show.firstAirDate?.take(4).orEmpty(),
                        posterPath = show.posterPath,
                        onClick = { onTvShowClick(show) },
                    )
                }
                if (isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier.size(width = 70.dp, height = 210.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            TvLoadingIndicator(size = 40.dp, iconSize = 20.dp)
                        }
                    }
                }
            }
            else -> Text(
                text = stringResource(Res.string.no_titles_available),
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvLoadingIndicator()
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(message, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(Res.string.try_again),
            color = AccentPink,
            modifier = Modifier.noRippleClickable(onClick = onRetry).padding(10.dp),
        )
    }
}

@Preview(name = "[Screen] [1] [DiscoverScreen] [Light]")
@Composable
fun DiscoverScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        DiscoverScreen(
            state = DiscoverUiState(
                isLoading = false,
                movies = listOf(
                    Movie(id = 1, title = "The Dark Knight", releaseDate = "2008", posterPath = null),
                ),
            ),
        )
    }
}

@Preview(name = "[Screen] [2] [DiscoverScreen] [Dark]")
@Composable
fun DiscoverScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        DiscoverScreen(
            state = DiscoverUiState(
                isLoading = false,
                movies = listOf(
                    Movie(id = 1, title = "The Dark Knight", releaseDate = "2008", posterPath = null),
                ),
            ),
        )
    }
}
