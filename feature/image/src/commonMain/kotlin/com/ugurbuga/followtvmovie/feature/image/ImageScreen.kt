package com.ugurbuga.followtvmovie.feature.image

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import com.ugurbuga.followtvmovie.core.designsystem.component.noRippleClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ugurbuga.followtvmovie.core.designsystem.component.FollowTvBackButton
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.reset_zoom
import followtvmovie.core.designsystem.generated.resources.zoomable_image
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun ImageRoute(
    viewModel: ImageViewModel,
    onBackClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ImageScreen(
        state = state,
        onBackClick = onBackClick,
    )
}

@Composable
fun ImageScreen(
    state: ImageUiState,
    onBackClick: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = state.currentIndex) { state.imageUrls.size }
    var isZoomed by remember { mutableStateOf(false) }
    var resetTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(pagerState.currentPage) {
        isZoomed = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = !isZoomed,
            ) { page ->
                ZoomableImage(
                    imageUrl = state.imageUrls[page],
                    isCurrentPage = page == pagerState.currentPage,
                    resetTrigger = if (page == pagerState.currentPage) resetTrigger else 0,
                    onZoomStateChanged = { zoomed ->
                        if (page == pagerState.currentPage) {
                            isZoomed = zoomed
                        }
                    },
                )
            }

            // Top-left floating Back Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                FollowTvBackButton(onClick = onBackClick)
            }

            // Page indicator at bottom
            if (state.imageUrls.size > 1) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${state.imageUrls.size}",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            // Reset zoom button at bottom right corner
            AnimatedVisibility(
                visible = isZoomed,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 32.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .noRippleClickable { resetTrigger++ },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.FitScreen,
                        contentDescription = stringResource(Res.string.reset_zoom),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomableImage(
    imageUrl: String,
    isCurrentPage: Boolean,
    resetTrigger: Int,
    onZoomStateChanged: (Boolean) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val animateZoom: (Float, Float, Float) -> Unit = remember(onZoomStateChanged) {
        { targetScale, targetX, targetY ->
            coroutineScope.launch {
                val startScale = scale
                val startX = offsetX
                val startY = offsetY
                val anim = Animatable(0f)
                anim.animateTo(1f, tween(300)) {
                    scale = startScale + (targetScale - startScale) * value
                    offsetX = startX + (targetX - startX) * value
                    offsetY = startY + (targetY - startY) * value
                }
                onZoomStateChanged(targetScale > 1.001f)
            }
        }
    }

    LaunchedEffect(resetTrigger, isCurrentPage) {
        if (!isCurrentPage) {
            scale = 1f
            offsetX = 0f
            offsetY = 0f
            onZoomStateChanged(false)
        } else if (resetTrigger > 0) {
            animateZoom(1f, 0f, 0f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.001f) {
                            animateZoom(1f, 0f, 0f)
                        } else {
                            animateZoom(2.5f, 0f, 0f)
                        }
                    }
                )
            }
            .pointerInput(containerSize) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var pastTouchSlop = false
                    val touchSlop = viewConfiguration.touchSlop
                    var panSum = Offset.Zero
                    var zoomSum = 1f

                    do {
                        val event = awaitPointerEvent()
                        val canceled = event.changes.any { it.isConsumed }
                        if (!canceled) {
                            val pointerCount = event.changes.size
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()

                            if (!pastTouchSlop) {
                                zoomSum *= zoomChange
                                panSum += panChange

                                val zoomMotion = kotlin.math.abs(1f - zoomSum)
                                val panMotion = panSum.getDistance()

                                if (scale > 1.001f || pointerCount > 1) {
                                    if (zoomMotion > 0.01f || panMotion > touchSlop) {
                                        pastTouchSlop = true
                                    }
                                }
                            }

                            if (pastTouchSlop) {
                                val newScale = (scale * zoomChange).coerceIn(1f, 5f)

                                val maxX = if (containerSize.width > 0 && newScale > 1f) {
                                    (containerSize.width * (newScale - 1f)) / 2f
                                } else 0f

                                val maxY = if (containerSize.height > 0 && newScale > 1f) {
                                    (containerSize.height * (newScale - 1f)) / 2f
                                } else 0f

                                val newOffsetX = if (newScale > 1f) {
                                    (offsetX + panChange.x).coerceIn(-maxX, maxX)
                                } else 0f

                                val newOffsetY = if (newScale > 1f) {
                                    (offsetY + panChange.y).coerceIn(-maxY, maxX)
                                } else 0f

                                scale = newScale
                                offsetX = newOffsetX
                                offsetY = newOffsetY

                                val isZoomed = newScale > 1.001f
                                onZoomStateChanged(isZoomed)

                                if (isZoomed || pointerCount > 1) {
                                    event.changes.forEach {
                                        if (it.positionChanged()) {
                                            it.consume()
                                        }
                                    }
                                }
                            }
                        }
                    } while (!canceled && event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = stringResource(Res.string.zoomable_image),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY,
                ),
            contentScale = ContentScale.Fit,
        )
    }
}

@Preview(name = "[Screen] [16] [ImageScreen] [Light]")
@Composable
fun ImageScreenLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        ImageScreen(
            state = ImageUiState(imageUrls = listOf(""), currentIndex = 0),
            onBackClick = {},
        )
    }
}

@Preview(name = "[Screen] [16] [ImageScreen] [Dark]")
@Composable
fun ImageScreenDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        ImageScreen(
            state = ImageUiState(imageUrls = listOf(""), currentIndex = 0),
            onBackClick = {},
        )
    }
}
