package com.ugurbuga.followtvmovie.feature.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import com.ugurbuga.followtvmovie.core.designsystem.component.TvLoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvBackButton
import com.ugurbuga.followtvmovie.core.designsystem.component.PosterCard
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.followtvmovie.core.domain.search.SearchMediaType
import com.ugurbuga.followtvmovie.core.domain.search.SearchResultItem
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.movie_single
import followtvmovie.core.designsystem.generated.resources.person_single
import followtvmovie.core.designsystem.generated.resources.search
import followtvmovie.core.designsystem.generated.resources.search_hint
import followtvmovie.core.designsystem.generated.resources.search_placeholder
import followtvmovie.core.designsystem.generated.resources.tv_show_single
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchRoute(
    viewModel: SearchViewModel,
    onBackClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    onPersonClick: (Int) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        onQueryChanged = viewModel::onQueryChanged,
        onClearQuery = viewModel::clearQuery,
        onBackClick = onBackClick,
        onMovieClick = onMovieClick,
        onTvShowClick = onTvShowClick,
        onPersonClick = onPersonClick,
    )
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit,
    onBackClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    onPersonClick: (Int) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(500)
        focusRequester.requestFocus()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FollowTvBackButton(onClick = onBackClick)
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChanged,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    placeholder = {
                        Text(
                            text = stringResource(Res.string.search_placeholder),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPink,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = onClearQuery) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            )
                        }
                    },
                )
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        TvLoadingIndicator()
                    }
                }

                state.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        )
                    }
                }

                state.query.isBlank() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.search_hint),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontSize = 15.sp,
                        )
                    }
                }

                state.results.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.search),
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontSize = 15.sp,
                        )
                    }
                }

                else -> {
                    val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(state.results, key = { "${it.mediaType}_${it.id}" }) { item ->
                            SearchResultCard(
                                item = item,
                                onClick = {
                                    when (item.mediaType) {
                                        SearchMediaType.MOVIE -> onMovieClick(item.id)
                                        SearchMediaType.TV_SHOW -> onTvShowClick(item.id)
                                        SearchMediaType.PERSON -> onPersonClick(item.id)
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
private fun SearchResultCard(
    item: SearchResultItem,
    onClick: () -> Unit,
) {
    val (labelRes, badgeColor) = when (item.mediaType) {
        SearchMediaType.MOVIE -> Res.string.movie_single to AccentPink
        SearchMediaType.TV_SHOW -> Res.string.tv_show_single to Color(0xFF3B82F6)
        SearchMediaType.PERSON -> Res.string.person_single to Color(0xFF10B981)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
    ) {
        PosterCard(
            title = item.title,
            subtitle = item.subtitle.orEmpty(),
            posterPath = item.imagePath,
            modifier = Modifier.fillMaxWidth(),
            onClick = onClick,
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(topStart = 10.dp, bottomEnd = 8.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            badgeColor.copy(alpha = 0.90f),
                            Color.Transparent,
                        ),
                    ),
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = stringResource(labelRes),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview(name = "[Screen] [1] [SearchScreen] [Light]")
@Composable
fun SearchScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        SearchScreen(
            state = SearchUiState(
                query = "Batman",
                isLoading = false,
                results = listOf(
                    SearchResultItem(
                        id = 1,
                        title = "The Dark Knight",
                        mediaType = SearchMediaType.MOVIE,
                        subtitle = "2008",
                    ),
                    SearchResultItem(
                        id = 2,
                        title = "Batman: The Animated Series",
                        mediaType = SearchMediaType.TV_SHOW,
                        subtitle = "1992",
                    ),
                    SearchResultItem(
                        id = 3,
                        title = "Christian Bale",
                        mediaType = SearchMediaType.PERSON,
                        subtitle = "Acting",
                    ),
                ),
            ),
            onQueryChanged = {},
            onClearQuery = {},
            onBackClick = {},
            onMovieClick = {},
            onTvShowClick = {},
            onPersonClick = {},
        )
    }
}

@Preview(name = "[Screen] [2] [SearchScreen] [Dark]")
@Composable
fun SearchScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        SearchScreen(
            state = SearchUiState(
                query = "Batman",
                isLoading = false,
                results = listOf(
                    SearchResultItem(
                        id = 1,
                        title = "The Dark Knight",
                        mediaType = SearchMediaType.MOVIE,
                        subtitle = "2008",
                    ),
                    SearchResultItem(
                        id = 2,
                        title = "Batman: The Animated Series",
                        mediaType = SearchMediaType.TV_SHOW,
                        subtitle = "1992",
                    ),
                    SearchResultItem(
                        id = 3,
                        title = "Christian Bale",
                        mediaType = SearchMediaType.PERSON,
                        subtitle = "Acting",
                    ),
                ),
            ),
            onQueryChanged = {},
            onClearQuery = {},
            onBackClick = {},
            onMovieClick = {},
            onTvShowClick = {},
            onPersonClick = {},
        )
    }
}
