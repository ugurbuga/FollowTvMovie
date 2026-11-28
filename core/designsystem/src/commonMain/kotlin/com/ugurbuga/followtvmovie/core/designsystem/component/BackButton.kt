package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.back
import org.jetbrains.compose.resources.stringResource

@Composable
fun FollowTvBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Black.copy(alpha = 0.5f),
    contentColor: Color = Color.White,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(Res.string.back),
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "[Component] [1] [FollowTvBackButton] [Light]")
@Composable
fun FollowTvBackButtonLightPreview() {
    com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme(
        themeMode = com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode.LIGHT,
    ) {
        FollowTvBackButton(onClick = {})
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "[Component] [1] [FollowTvBackButton] [Dark]")
@Composable
fun FollowTvBackButtonDarkPreview() {
    com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme(
        themeMode = com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode.DARK,
    ) {
        FollowTvBackButton(onClick = {})
    }
}
