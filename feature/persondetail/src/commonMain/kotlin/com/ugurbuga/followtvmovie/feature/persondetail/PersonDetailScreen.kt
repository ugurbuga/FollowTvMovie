package com.ugurbuga.followtvmovie.feature.persondetail

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import com.ugurbuga.followtvmovie.core.designsystem.component.noRippleClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ugurbuga.followtvmovie.core.designsystem.component.ExpandableOverviewText
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvBackButton
import com.ugurbuga.followtvmovie.core.designsystem.component.PosterCard
import com.ugurbuga.followtvmovie.core.designsystem.component.TvLoadingIndicator
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.movie.Movie
import com.ugurbuga.followtvmovie.core.domain.person.PersonDetail
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.biography
import followtvmovie.core.designsystem.generated.resources.known_movies
import followtvmovie.core.designsystem.generated.resources.known_tv_shows
import followtvmovie.core.designsystem.generated.resources.try_again
import org.jetbrains.compose.resources.stringResource

private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"

@Composable
fun PersonDetailRoute(
    viewModel: PersonDetailViewModel,
    onBackClick: () -> Unit,
    onMovieClick: (Int) -> Unit = {},
    onTvShowClick: (Int) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PersonDetailScreen(
        state = state,
        onBackClick = onBackClick,
        onRetry = viewModel::loadDetail,
        onMovieClick = onMovieClick,
        onTvShowClick = onTvShowClick,
        onSaveClick = viewModel::toggleSaveStatus,
    )
}

@Composable
fun PersonDetailScreen(
    state: PersonDetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onMovieClick: (Int) -> Unit = {},
    onTvShowClick: (Int) -> Unit = {},
    onSaveClick: () -> Unit = {},
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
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
            state.person != null -> {
                val person = state.person
                val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

                var toolbarHeightPx by remember { mutableStateOf(0f) }
                val density = LocalDensity.current
                val defaultToolbarHeightPx = with(density) { 96.dp.toPx() }

                val toolbarAlphaProgress by remember {
                    derivedStateOf {
                        val actualToolbarHeight = if (toolbarHeightPx > 0f) toolbarHeightPx else defaultToolbarHeightPx
                        if (listState.firstVisibleItemIndex > 1) {
                            1f
                        } else {
                            val titleItem = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == 1 }
                            if (titleItem != null && actualToolbarHeight > 0f) {
                                val titleTop = titleItem.offset.toFloat()
                                if (titleTop >= actualToolbarHeight) {
                                    0f
                                } else {
                                    ((actualToolbarHeight - titleTop) / titleItem.size.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                }
                            } else if (listState.firstVisibleItemIndex == 1) {
                                1f
                            } else {
                                0f
                            }
                        }
                    }
                }

                val toolbarAlpha by animateFloatAsState(
                    targetValue = toolbarAlphaProgress,
                    animationSpec = tween(durationMillis = 150),
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        // Cinematic Cover Backdrop
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(320.dp),
                            ) {
                                if (person.profilePath != null) {
                                    var isProfileLoading by remember(person.profilePath) { mutableStateOf(true) }

                                    AsyncImage(
                                        model = "$IMAGE_BASE_URL${person.profilePath}",
                                        contentDescription = person.name,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        onLoading = { isProfileLoading = true },
                                        onSuccess = { isProfileLoading = false },
                                        onError = { isProfileLoading = false },
                                    )

                                    if (isProfileLoading) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            TvLoadingIndicator(size = 56.dp, iconSize = 28.dp)
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.surface),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = person.name.take(1),
                                            color = AccentPink,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 64.sp,
                                        )
                                    }
                                }

                                // Bottom 25% gradient fade to background
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(0.25f)
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    MaterialTheme.colorScheme.background,
                                                ),
                                            ),
                                        ),
                                )
                            }
                        }

                        // Person Name
                        item {
                            Text(
                                text = person.name,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                            )
                        }

                        // Department & Birth Info
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val department = person.knownForDepartment
                                if (!department.isNullOrBlank()) {
                                    Text(
                                        text = department,
                                        color = AccentPink,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                val placeOfBirth = person.placeOfBirth
                                if (!placeOfBirth.isNullOrBlank()) {
                                    Text(
                                        text = placeOfBirth,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                val birthday = person.birthday
                                if (!birthday.isNullOrBlank()) {
                                    val deathday = person.deathday
                                    Text(
                                        text = birthday + (if (!deathday.isNullOrBlank()) " - $deathday" else ""),
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }

                        if (person.biography.isNotBlank()) {
                            item {
                                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                                    Text(
                                        text = stringResource(Res.string.biography),
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    ExpandableOverviewText(
                                        text = person.biography,
                                        maxLines = 5,
                                    )
                                }
                            }
                        }

                        if (person.movies.isNotEmpty()) {
                            item {
                                MovieListSection(
                                    title = stringResource(Res.string.known_movies),
                                    movies = person.movies,
                                    onMovieClick = onMovieClick,
                                )
                            }
                        }

                        if (person.tvShows.isNotEmpty()) {
                            item {
                                TvListSection(
                                    title = stringResource(Res.string.known_tv_shows),
                                    tvShows = person.tvShows,
                                    onTvShowClick = onTvShowClick,
                                )
                            }
                        }
                    }

                    // Collapsing Toolbar Overlay
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .onGloballyPositioned { coordinates ->
                                toolbarHeightPx = coordinates.size.height.toFloat()
                            },
                        color = MaterialTheme.colorScheme.background.copy(alpha = toolbarAlpha),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            FollowTvBackButton(
                                onClick = onBackClick,
                                modifier = Modifier.align(Alignment.CenterStart),
                                containerColor = Color.Black.copy(alpha = 0.5f * (1f - toolbarAlpha)),
                                contentColor = lerp(Color.White, MaterialTheme.colorScheme.onBackground, toolbarAlpha),
                            )

                            Text(
                                text = person.name,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 48.dp)
                                    .align(Alignment.Center)
                                    .alpha(toolbarAlpha),
                            )

                            IconButton(
                                onClick = onSaveClick,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f * (1f - toolbarAlpha))),
                            ) {
                                Icon(
                                    imageVector = if (state.savedStatus != null) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Save",
                                    tint = if (state.savedStatus != null) AccentPink else lerp(Color.White, MaterialTheme.colorScheme.onBackground, toolbarAlpha),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieListSection(title: String, movies: List<Movie>, onMovieClick: (Int) -> Unit) {
    val listState = rememberSaveable(title, saver = LazyListState.Saver) { LazyListState() }
    Column {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(movies, key = { it.id }) { movie ->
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

@Composable
private fun TvListSection(title: String, tvShows: List<TvShow>, onTvShowClick: (Int) -> Unit) {
    val listState = rememberSaveable(title, saver = LazyListState.Saver) { LazyListState() }
    Column {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(tvShows, key = { it.id }) { show ->
                PosterCard(
                    title = show.name,
                    subtitle = show.firstAirDate?.take(4).orEmpty(),
                    posterPath = show.posterPath,
                    onClick = { onTvShowClick(show.id) },
                )
            }
        }
    }
}

@Preview(name = "[Screen] [14] [PersonDetailScreen] [Light]")
@Composable
fun PersonDetailScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        PersonDetailScreen(
            state = PersonDetailUiState(
                isLoading = false,
                person = PersonDetail(
                    id = 1,
                    name = "Christian Bale",
                    biography = "Christian Charles Philip Bale is an English actor...",
                    birthday = "1974-01-30",
                    deathday = null,
                    placeOfBirth = "Haverfordwest, Pembrokeshire, Wales, UK",
                    profilePath = null,
                    knownForDepartment = "Acting",
                    movies = emptyList(),
                    tvShows = emptyList(),
                ),
                savedStatus = null,
            ),
            onBackClick = {},
            onRetry = {},
        )
    }
}

@Preview(name = "[Screen] [14] [PersonDetailScreen] [Dark]")
@Composable
fun PersonDetailScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        PersonDetailScreen(
            state = PersonDetailUiState(
                isLoading = false,
                person = PersonDetail(
                    id = 1,
                    name = "Christian Bale",
                    biography = "Christian Charles Philip Bale is an English actor...",
                    birthday = "1974-01-30",
                    deathday = null,
                    placeOfBirth = "Haverfordwest, Pembrokeshire, Wales, UK",
                    profilePath = null,
                    knownForDepartment = "Acting",
                    movies = emptyList(),
                    tvShows = emptyList(),
                ),
                savedStatus = WatchStatus.FAVORITE,
            ),
            onBackClick = {},
            onRetry = {},
        )
    }
}
