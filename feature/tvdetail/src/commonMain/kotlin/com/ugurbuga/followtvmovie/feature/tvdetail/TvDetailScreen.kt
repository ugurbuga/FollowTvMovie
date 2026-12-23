package com.ugurbuga.followtvmovie.feature.tvdetail

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import com.ugurbuga.followtvmovie.core.designsystem.component.noRippleClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.ugurbuga.followtvmovie.core.designsystem.component.TvLoadingIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ugurbuga.followtvmovie.core.designsystem.component.BackdropPlaceholder
import com.ugurbuga.followtvmovie.core.designsystem.component.ExpandableOverviewText
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvBackButton
import com.ugurbuga.followtvmovie.core.designsystem.component.PosterCard
import com.ugurbuga.followtvmovie.core.designsystem.component.WatchStatusBottomSheet
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.common.Cast
import com.ugurbuga.followtvmovie.core.domain.common.Video
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import com.ugurbuga.followtvmovie.core.domain.tv.TvShow
import com.ugurbuga.followtvmovie.core.domain.tv.TvShowDetail
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.cast
import followtvmovie.core.designsystem.generated.resources.episodes_prefix
import followtvmovie.core.designsystem.generated.resources.first_air_date_prefix
import followtvmovie.core.designsystem.generated.resources.images
import followtvmovie.core.designsystem.generated.resources.original_name_prefix
import followtvmovie.core.designsystem.generated.resources.recommendations
import followtvmovie.core.designsystem.generated.resources.seasons_prefix
import followtvmovie.core.designsystem.generated.resources.similar_tv_shows
import followtvmovie.core.designsystem.generated.resources.try_again
import followtvmovie.core.designsystem.generated.resources.videos
import org.jetbrains.compose.resources.stringResource

private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"

@Composable
fun TvDetailRoute(
    viewModel: TvDetailViewModel,
    onBackClick: () -> Unit,
    onTvShowClick: (Int) -> Unit = {},
    onCastClick: (Int) -> Unit = {},
    onVideoClick: (String) -> Unit = {},
    onImageClick: (List<String>, Int) -> Unit = { _, _ -> },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TvDetailScreen(
        state = state,
        onBackClick = onBackClick,
        onRetry = viewModel::loadDetail,
        onTvShowClick = onTvShowClick,
        onCastClick = onCastClick,
        onVideoClick = onVideoClick,
        onImageClick = onImageClick,
        onSaveClick = viewModel::onSaveButtonClick,
        onStatusSelected = { status -> viewModel.setWatchStatus(status) },
        onRemoveClick = viewModel::removeFromSaved,
        onClearMessage = viewModel::clearUserMessage,
    )
}

@Composable
fun TvDetailScreen(
    state: TvDetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onTvShowClick: (Int) -> Unit = {},
    onCastClick: (Int) -> Unit = {},
    onVideoClick: (String) -> Unit = {},
    onImageClick: (List<String>, Int) -> Unit = { _, _ -> },
    onSaveClick: () -> Boolean = { true },
    onStatusSelected: (WatchStatus) -> Unit = {},
    onRemoveClick: () -> Unit = {},
    onClearMessage: () -> Unit = {},
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val userMsg = state.userMessage
    LaunchedEffect(userMsg) {
        if (!userMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(userMsg)
            onClearMessage()
        }
    }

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
            state.tvShow != null -> {
                val tv = state.tvShow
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
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                val imagePath = tv.backdropPath ?: tv.posterPath
                                if (imagePath != null) {
                                    var isBackdropLoading by remember(imagePath) { mutableStateOf(true) }

                                    AsyncImage(
                                        model = "$IMAGE_BASE_URL$imagePath",
                                        contentDescription = "${tv.name} backdrop",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        onLoading = { isBackdropLoading = true },
                                        onSuccess = { isBackdropLoading = false },
                                        onError = { isBackdropLoading = false },
                                    )

                                    if (isBackdropLoading) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            TvLoadingIndicator(size = 56.dp, iconSize = 28.dp)
                                        }
                                    }
                                } else {
                                    BackdropPlaceholder(modifier = Modifier.fillMaxSize())
                                }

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

                        item {
                            Text(
                                text = tv.name,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                            )
                        }

                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f, fill = false).padding(end = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        val originalName = tv.originalName
                                        if (!originalName.isNullOrBlank() && originalName != tv.name) {
                                            val prefix = stringResource(Res.string.original_name_prefix)
                                            Text(
                                                text = buildAnnotatedString {
                                                    withStyle(SpanStyle(fontWeight = FontWeight.Normal)) {
                                                        append(prefix)
                                                    }
                                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                                        append(originalName)
                                                    }
                                                },
                                                color = MaterialTheme.colorScheme.onBackground,
                                                fontSize = 14.sp,
                                            )
                                        }
                                        if (!tv.firstAirDate.isNullOrBlank()) {
                                            Text(
                                                text = stringResource(Res.string.first_air_date_prefix) + tv.firstAirDate,
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                                fontSize = 14.sp,
                                            )
                                        }
                                        @OptIn(ExperimentalLayoutApi::class)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            if (tv.numberOfSeasons != null) {
                                                Text(
                                                    text = "${stringResource(Res.string.seasons_prefix)}${tv.numberOfSeasons}",
                                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                                    fontSize = 13.sp,
                                                )
                                            }
                                            if (tv.numberOfEpisodes != null) {
                                                Text(
                                                    text = "${stringResource(Res.string.episodes_prefix)}${tv.numberOfEpisodes}",
                                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                                    fontSize = 13.sp,
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RatingBadge(rating = tv.voteAverage)
                                    }
                                }

                                if (tv.genres.isNotEmpty()) {
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        tv.genres.forEach { genre ->
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                            ) {
                                                Text(
                                                    text = genre,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                if (tv.overview.isNotBlank()) {
                                    ExpandableOverviewText(text = tv.overview)
                                }
                            }
                        }

                        if (tv.videos.isNotEmpty()) {
                            item {
                                VideosSection(videos = tv.videos, onVideoClick = onVideoClick)
                            }
                        }

                        if (tv.casts.isNotEmpty()) {
                            item {
                                CastSection(casts = tv.casts, onCastClick = onCastClick)
                            }
                        }

                        if (tv.images.isNotEmpty()) {
                            item {
                                ImagesSection(images = tv.images, onImageClick = onImageClick)
                            }
                        }

                        if (tv.recommendations.isNotEmpty()) {
                            item {
                                TvListSection(title = stringResource(Res.string.recommendations), tvShows = tv.recommendations, onTvShowClick = onTvShowClick)
                            }
                        }

                        if (tv.similar.isNotEmpty()) {
                            item {
                                TvListSection(title = stringResource(Res.string.similar_tv_shows), tvShows = tv.similar, onTvShowClick = onTvShowClick)
                            }
                        }
                    }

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
                                text = tv.name,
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
                                onClick = {
                                    if (onSaveClick()) {
                                        showBottomSheet = true
                                    }
                                },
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

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                    )

                    if (showBottomSheet) {
                        WatchStatusBottomSheet(
                            currentStatus = state.savedStatus,
                            onStatusSelected = onStatusSelected,
                            onRemoveSelected = onRemoveClick,
                            onDismissRequest = { showBottomSheet = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideosSection(videos: List<Video>, onVideoClick: (String) -> Unit) {
    if (videos.isEmpty()) return
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    Column {
        Text(
            text = stringResource(Res.string.videos),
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
            items(videos) { video ->
                Box(
                    modifier = Modifier
                        .size(width = 200.dp, height = 120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .noRippleClickable(onClick = { onVideoClick(video.key) }),
                ) {
                    AsyncImage(
                        model = "https://img.youtube.com/vi/${video.key}/hqdefault.jpg",
                        contentDescription = video.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.8f),
                                    ),
                                    startY = 40f,
                                )
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Red.copy(alpha = 0.9f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Text(
                        text = video.name,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CastSection(casts: List<Cast>, onCastClick: (Int) -> Unit) {
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    Column {
        Text(
            text = stringResource(Res.string.cast),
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
            items(casts) { cast ->
                Column(
                    modifier = Modifier
                        .width(90.dp)
                        .noRippleClickable { onCastClick(cast.id) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                    ) {
                        if (cast.profilePath != null) {
                            AsyncImage(
                                model = "$IMAGE_BASE_URL${cast.profilePath}",
                                contentDescription = cast.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(cast.name.take(1), color = AccentPink, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = cast.name,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val character = cast.character
                    if (!character.isNullOrBlank()) {
                        Text(
                            text = character,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImagesSection(images: List<String>, onImageClick: (List<String>, Int) -> Unit) {
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    Column {
        Text(
            text = stringResource(Res.string.images),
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
            itemsIndexed(images) { index, imagePath ->
                Box(
                    modifier = Modifier
                        .size(width = 180.dp, height = 110.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .noRippleClickable(onClick = {
                            val fullUrls = images.map { "$IMAGE_BASE_URL$it" }
                            onImageClick(fullUrls, index)
                        }),
                ) {
                    AsyncImage(
                        model = "$IMAGE_BASE_URL$imagePath",
                        contentDescription = stringResource(Res.string.images),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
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
            items(tvShows, key = TvShow::id) { tvShow ->
                PosterCard(
                    title = tvShow.name,
                    subtitle = tvShow.firstAirDate?.take(4).orEmpty(),
                    posterPath = tvShow.posterPath,
                    onClick = { onTvShowClick(tvShow.id) },
                )
            }
        }
    }
}

@Composable
private fun RatingBadge(rating: Double) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = (rating * 10).toInt().toString() + "%",
            color = AccentPink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private val sampleTvShowDetailWithUrls = TvShowDetail(
    id = 1396,
    name = "Breaking Bad",
    originalName = "Breaking Bad",
    overview = "Walter White, a New Mexico chemistry teacher...",
    firstAirDate = "2008-01-20",
    posterPath = "/ggFHVNu6YYI5L9pCfOacjizRGt.jpg",
    backdropPath = "/tsRy63Mu5cu8etL1X7ZLyf7UP1M.jpg",
    voteAverage = 8.9,
    numberOfSeasons = 5,
    numberOfEpisodes = 62,
    genres = listOf("Drama", "Crime"),
    casts = emptyList(),
    videos = emptyList(),
    images = emptyList(),
    similar = emptyList(),
    recommendations = emptyList(),
)

@Preview(name = "[Screen] [13] [TvDetailScreen] [Light]")
@Composable
fun TvDetailScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        TvDetailScreen(
            state = TvDetailUiState(isLoading = false, tvShow = sampleTvShowDetailWithUrls),
            onBackClick = {},
            onRetry = {},
        )
    }
}

@Preview(name = "[Screen] [13] [TvDetailScreen] [Dark]")
@Composable
fun TvDetailScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        TvDetailScreen(
            state = TvDetailUiState(isLoading = false, tvShow = sampleTvShowDetailWithUrls),
            onBackClick = {},
            onRetry = {},
        )
    }
}
