package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.poster_content_description
import org.jetbrains.compose.resources.stringResource

private const val POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500"

@Composable
fun PosterCard(
    title: String,
    subtitle: String,
    posterPath: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    // Theme-adaptive overlay and text colors
    val overlayBaseColor = if (isLight) Color.White else Color.Black
    val textColor = if (isLight) Color(0xFF1A1A1A) else Color.White
    val cardBg = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .size(width = 132.dp, height = 210.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(cardBg)
            .clickable(onClick = onClick),
    ) {
        if (posterPath != null) {
            var isImageLoading by remember(posterPath) { mutableStateOf(true) }

            AsyncImage(
                model = "$POSTER_BASE_URL$posterPath",
                contentDescription = stringResource(Res.string.poster_content_description, title),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onLoading = { isImageLoading = true },
                onSuccess = { isImageLoading = false },
                onError = { isImageLoading = false },
            )

            if (isImageLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    TvLoadingIndicator(size = 40.dp, iconSize = 20.dp)
                }
            }
        } else {
            // Elegant placeholder for missing poster adapted to light / dark theme
            val placeholderGradientColors = if (isLight) {
                listOf(
                    Color(0xFFF7F2F6),
                    Color(0xFFEDE8EE),
                    Color(0xFFE2DCE4),
                )
            } else {
                listOf(
                    Color(0xFF2A2330),
                    Color(0xFF19171C),
                    Color(0xFF100F13),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = placeholderGradientColors,
                            center = Offset(132f, 120f),
                            radius = 320f,
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // TV Icon in a subtle glowing circular container
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(AccentPink.copy(alpha = if (isLight) 0.14f else 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = null,
                        tint = AccentPink,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        // Year / Subtitle in exact top-right corner with 55% transparent background (white for light, black for dark)
        if (subtitle.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(bottomStart = 8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                overlayBaseColor.copy(alpha = 0.90f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .padding(horizontal = 4.dp, vertical = 0.dp),
            ) {
                Text(
                    text = subtitle,
                    color = textColor,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // Bottom title container with gradient applied only behind the title area (white in light, black in dark)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            overlayBaseColor.copy(alpha = 0.90f),
                        ),
                    ),
                )
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = title,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "[Component] [6] [PosterCard] [WithPoster Dark]")
@Composable
fun PosterCardWithPosterDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Box(modifier = Modifier.padding(16.dp)) {
            PosterCard(
                title = "The Dark Knight",
                subtitle = "2008",
                posterPath = "/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
            )
        }
    }
}

@Preview(name = "[Component] [6] [PosterCard] [WithPoster Light]")
@Composable
fun PosterCardWithPosterLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            PosterCard(
                title = "The Dark Knight",
                subtitle = "2008",
                posterPath = "/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
            )
        }
    }
}

@Preview(name = "[Component] [6] [PosterCard] [Placeholder Dark]")
@Composable
fun PosterCardPlaceholderDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Box(modifier = Modifier.padding(16.dp)) {
            PosterCard(
                title = "Inception",
                subtitle = "2010",
                posterPath = null,
            )
        }
    }
}

@Preview(name = "[Component] [6] [PosterCard] [Placeholder Light]")
@Composable
fun PosterCardPlaceholderLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            PosterCard(
                title = "Inception",
                subtitle = "2010",
                posterPath = null,
            )
        }
    }
}

@Preview(name = "[Component] [6] [PosterCard] [ThreeLines Dark]")
@Composable
fun PosterCardThreeLinesDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Box(modifier = Modifier.padding(16.dp)) {
            PosterCard(
                title = "Spider-Man: Across the Spider-Verse Part Two",
                subtitle = "2024",
                posterPath = null,
            )
        }
    }
}

@Preview(name = "[Component] [6] [PosterCard] [ThreeLines Light]")
@Composable
fun PosterCardThreeLinesLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            PosterCard(
                title = "Spider-Man: Across the Spider-Verse Part Two",
                subtitle = "2024",
                posterPath = null,
            )
        }
    }
}
