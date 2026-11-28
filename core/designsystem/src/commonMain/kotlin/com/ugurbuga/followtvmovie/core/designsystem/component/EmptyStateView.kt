package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.SecondaryPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode

@Composable
fun EmptyStateView(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "EmptyStateAnimation")

    val translateY by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "EmptyStateFloat",
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "EmptyStatePulse",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Floating animated icon container with glowing ambient gradient
        Box(
            modifier = Modifier
                .offset(y = translateY.dp)
                .scale(scale)
                .size(100.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AccentPink.copy(alpha = 0.25f),
                            SecondaryPink.copy(alpha = 0.10f),
                            AccentPink.copy(alpha = 0.02f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(AccentPink.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AccentPink,
                    modifier = Modifier.size(36.dp),
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        if (!description.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = description,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )
        }
    }
}

@Preview(name = "[Component] [3] [EmptyStateView] [Movies Light]")
@Composable
fun EmptyStateMoviesLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Surface {
            EmptyStateView(
                title = "No Movies Saved Yet",
                description = "Explore popular and upcoming movies to add them to your watchlist.",
                icon = Icons.Default.Movie,
            )
        }
    }
}

@Preview(name = "[Component] [3] [EmptyStateView] [Movies Dark]")
@Composable
fun EmptyStateMoviesDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Surface {
            EmptyStateView(
                title = "No Movies Saved Yet",
                description = "Explore popular and upcoming movies to add them to your watchlist.",
                icon = Icons.Default.Movie,
            )
        }
    }
}

@Preview(name = "[Component] [3] [EmptyStateView] [Tv Light]")
@Composable
fun EmptyStateTvLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Surface {
            EmptyStateView(
                title = "No TV Shows Saved Yet",
                description = "Explore trending series and mark your favorites to track new episodes.",
                icon = Icons.Default.Tv,
            )
        }
    }
}

@Preview(name = "[Component] [3] [EmptyStateView] [Tv Dark]")
@Composable
fun EmptyStateTvDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Surface {
            EmptyStateView(
                title = "No TV Shows Saved Yet",
                description = "Explore trending series and mark your favorites to track new episodes.",
                icon = Icons.Default.Tv,
            )
        }
    }
}
