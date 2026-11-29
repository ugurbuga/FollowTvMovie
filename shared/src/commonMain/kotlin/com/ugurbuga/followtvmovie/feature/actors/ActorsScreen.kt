package com.ugurbuga.followtvmovie.feature.actors

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import androidx.compose.ui.tooling.preview.Preview
import com.ugurbuga.followtvmovie.core.domain.favorite.MediaType
import com.ugurbuga.followtvmovie.core.domain.favorite.SavedMediaItem
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.no_saved_actors
import followtvmovie.core.designsystem.generated.resources.persons
import org.jetbrains.compose.resources.stringResource

private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"

@Composable
fun ActorsRoute(
    viewModel: ActorsViewModel,
    onActorClick: (Int) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ActorsScreen(
        state = state,
        onActorClick = onActorClick,
    )
}

@Composable
fun ActorsScreen(
    state: ActorsUiState,
    onActorClick: (Int) -> Unit,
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
                    text = stringResource(Res.string.persons),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (state.items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.no_saved_actors),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )
                }
            } else {
                val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        ActorItemCard(
                            item = item,
                            onClick = { onActorClick(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActorItemCard(
    item: SavedMediaItem,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            if (item.posterPath != null) {
                AsyncImage(
                    model = "$IMAGE_BASE_URL${item.posterPath}",
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    text = item.title.take(1),
                    color = AccentPink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(name = "[Screen] [7] [ActorsScreen] [Light]")
@Composable
fun ActorsScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        ActorsScreen(
            state = ActorsUiState(
                items = listOf(
                    SavedMediaItem(
                        id = 1,
                        mediaType = MediaType.PERSON,
                        status = WatchStatus.FAVORITE,
                        title = "Christian Bale",
                        posterPath = null,
                        releaseDate = null,
                    ),
                    SavedMediaItem(
                        id = 2,
                        mediaType = MediaType.PERSON,
                        status = WatchStatus.FAVORITE,
                        title = "Cillian Murphy",
                        posterPath = null,
                        releaseDate = null,
                    ),
                ),
            ),
            onActorClick = {},
        )
    }
}

@Preview(name = "[Screen] [7] [ActorsScreen] [Dark]")
@Composable
fun ActorsScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        ActorsScreen(
            state = ActorsUiState(
                items = listOf(
                    SavedMediaItem(
                        id = 1,
                        mediaType = MediaType.PERSON,
                        status = WatchStatus.FAVORITE,
                        title = "Christian Bale",
                        posterPath = null,
                        releaseDate = null,
                    ),
                    SavedMediaItem(
                        id = 2,
                        mediaType = MediaType.PERSON,
                        status = WatchStatus.FAVORITE,
                        title = "Cillian Murphy",
                        posterPath = null,
                        releaseDate = null,
                    ),
                ),
            ),
            onActorClick = {},
        )
    }
}
