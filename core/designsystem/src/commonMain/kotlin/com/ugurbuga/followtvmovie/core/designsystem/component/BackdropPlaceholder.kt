package com.ugurbuga.followtvmovie.core.designsystem.component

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode

@Composable
fun BackdropPlaceholder(
    modifier: Modifier = Modifier,
) {
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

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
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = placeholderGradientColors,
                    center = Offset(300f, 200f),
                    radius = 500f,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(AccentPink.copy(alpha = if (isLight) 0.14f else 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Tv,
                contentDescription = null,
                tint = AccentPink,
                modifier = Modifier.size(38.dp),
            )
        }
    }
}

@Preview(name = "[Component] [2] [BackdropPlaceholder] [Light]")
@Composable
fun BackdropPlaceholderLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.size(width = 360.dp, height = 240.dp)) {
            BackdropPlaceholder()
        }
    }
}

@Preview(name = "[Component] [2] [BackdropPlaceholder] [Dark]")
@Composable
fun BackdropPlaceholderDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Box(modifier = Modifier.size(width = 360.dp, height = 240.dp)) {
            BackdropPlaceholder()
        }
    }
}
