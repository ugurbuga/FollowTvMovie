package com.ugurbuga.followtvmovie.feature.upcoming

import androidx.compose.foundation.background
import com.ugurbuga.followtvmovie.core.designsystem.component.noRippleClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.ugurbuga.followtvmovie.core.designsystem.component.EmptyStateView
import com.ugurbuga.followtvmovie.core.designsystem.component.TvLoadingIndicator
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvTabBar
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.SecondaryPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.common.calculateDaysRemaining
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.day
import followtvmovie.core.designsystem.generated.resources.days
import followtvmovie.core.designsystem.generated.resources.movies
import followtvmovie.core.designsystem.generated.resources.no_soon_movies
import followtvmovie.core.designsystem.generated.resources.no_soon_tv_shows
import followtvmovie.core.designsystem.generated.resources.soon
import followtvmovie.core.designsystem.generated.resources.today
import followtvmovie.core.designsystem.generated.resources.tv_shows
import org.jetbrains.compose.resources.stringResource

private const val POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500"

@Composable
fun SoonRoute(
    viewModel: SoonViewModel,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SoonScreen(
        state = state,
        onTabSelected = viewModel::selectTab,
        onMovieClick = onMovieClick,
        onTvShowClick = onTvShowClick,
    )
}

@Composable
fun SoonScreen(
    state: SoonUiState,
    onTabSelected: (SoonTab) -> Unit = {},
    onMovieClick: (Int) -> Unit = {},
    onTvShowClick: (Int) -> Unit = {},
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
                    text = stringResource(Res.string.soon),
                    color = AccentPink,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Tabs: Movies | TV Shows
            FollowTvTabBar(
                tabs = listOf(
                    stringResource(Res.string.movies),
                    stringResource(Res.string.tv_shows),
                ),
                selectedTabIndex = if (state.selectedTab == SoonTab.MOVIES) 0 else 1,
                onTabSelected = { index ->
                    onTabSelected(if (index == 0) SoonTab.MOVIES else SoonTab.TV_SHOWS)
                },
            )

            val currentItems = if (state.selectedTab == SoonTab.MOVIES) state.movieItems else state.tvShowItems

            when {
                state.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    TvLoadingIndicator()
                }

                currentItems.isEmpty() -> EmptyStateView(
                    title = stringResource(
                        if (state.selectedTab == SoonTab.MOVIES) Res.string.no_soon_movies else Res.string.no_soon_tv_shows,
                    ),
                    icon = Icons.Default.CalendarMonth,
                )

                else -> {
                    val listState = rememberSaveable(state.selectedTab, saver = LazyListState.Saver) { LazyListState() }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                    ) {
                        itemsIndexed(currentItems, key = { _, item -> "${item.mediaType}_${item.id}" }) { index, item ->
                            SoonTimelineRow(
                                item = item,
                                isFirst = index == 0,
                                isLast = index == currentItems.lastIndex,
                                onClick = {
                                    if (item.mediaType == MediaType.MOVIE) {
                                        onMovieClick(item.id)
                                    } else {
                                        onTvShowClick(item.id)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoonTimelineRow(
    item: SavedMediaItem,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
) {
    val targetDate = if (item.mediaType == MediaType.TV_SHOW) {
        item.nextEpisodeAirDate ?: item.releaseDate
    } else {
        item.releaseDate
    }
    val daysRemaining = calculateDaysRemaining(targetDate)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .noRippleClickable(onClick = onClick)
            .padding(horizontal = 20.dp),
    ) {
        // Timeline vertical line segments with smooth gradient
        if (!isFirst) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 26.dp)
                    .width(3.dp)
                    .height(65.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(SecondaryPink, AccentPink),
                        ),
                    ),
            )
        }

        if (!isLast) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 26.dp)
                    .width(3.dp)
                    .height(65.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(AccentPink, SecondaryPink),
                        ),
                    ),
            )
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Poster Card
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(114.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                if (item.posterPath != null) {
                    AsyncImage(
                        model = "$POSTER_BASE_URL${item.posterPath}",
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AccentPink.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (item.mediaType == MediaType.MOVIE) Icons.Default.Movie else Icons.Default.Tv,
                            contentDescription = null,
                            tint = AccentPink,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Title and Date
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = item.title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = targetDate.orEmpty(),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Circle badge showing days remaining
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(AccentPink),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (daysRemaining == 0L) {
                        Text(
                            text = stringResource(Res.string.today),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Text(
                            text = daysRemaining.toString(),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 16.sp,
                        )
                        Text(
                            text = if (daysRemaining == 1L) stringResource(Res.string.day) else stringResource(Res.string.days),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 11.sp,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "[Screen] [10] [SoonScreen] [Light]")
@Composable
fun SoonScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        SoonScreen(
            state = SoonUiState(
                isLoading = false,
                selectedTab = SoonTab.MOVIES,
                movieItems = listOf(
                    SavedMediaItem(
                        id = 1,
                        mediaType = MediaType.MOVIE,
                        status = WatchStatus.WATCH_LATER,
                        title = "The Lost City",
                        posterPath = null,
                        releaseDate = "2026-04-10",
                    ),
                    SavedMediaItem(
                        id = 2,
                        mediaType = MediaType.MOVIE,
                        status = WatchStatus.WATCH_LATER,
                        title = "Sonic the Hedgehog 2",
                        posterPath = null,
                        releaseDate = "2026-04-16",
                    ),
                ),
            ),
        )
    }
}

@Preview(name = "[Screen] [10] [SoonScreen] [Dark]")
@Composable
fun SoonScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        SoonScreen(
            state = SoonUiState(
                isLoading = false,
                selectedTab = SoonTab.MOVIES,
                movieItems = listOf(
                    SavedMediaItem(
                        id = 1,
                        mediaType = MediaType.MOVIE,
                        status = WatchStatus.WATCH_LATER,
                        title = "The Lost City",
                        posterPath = null,
                        releaseDate = "2026-04-10",
                    ),
                    SavedMediaItem(
                        id = 2,
                        mediaType = MediaType.MOVIE,
                        status = WatchStatus.WATCH_LATER,
                        title = "Sonic the Hedgehog 2",
                        posterPath = null,
                        releaseDate = "2026-04-16",
                    ),
                ),
            ),
        )
    }
}
