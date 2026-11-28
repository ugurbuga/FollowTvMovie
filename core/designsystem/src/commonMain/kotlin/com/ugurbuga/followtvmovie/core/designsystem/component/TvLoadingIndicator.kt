package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.SecondaryPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode

@Composable
fun TvLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    iconSize: Dp = 32.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "TvLoadingTransition")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "RotationAngle",
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "PulseScale",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        // Rotating Gradient Spinner Ring
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .rotate(rotation),
        ) {
            val sweepGradient = Brush.sweepGradient(
                colors = listOf(
                    AccentPink,
                    SecondaryPink,
                    AccentPink.copy(alpha = 0.15f),
                    AccentPink,
                ),
            )
            drawCircle(
                brush = sweepGradient,
                style = Stroke(width = 4.dp.toPx()),
            )
        }

        // Inner glowing container with pulsing TV Icon
        Box(
            modifier = Modifier
                .size(size - 12.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(AccentPink.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Tv,
                contentDescription = "Loading...",
                tint = AccentPink,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Preview(name = "[Component] [7] [TvLoadingIndicator] [Light]")
@Composable
fun TvLoadingIndicatorLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            TvLoadingIndicator()
        }
    }
}

@Preview(name = "[Component] [7] [TvLoadingIndicator] [Dark]")
@Composable
fun TvLoadingIndicatorDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            TvLoadingIndicator()
        }
    }
}
