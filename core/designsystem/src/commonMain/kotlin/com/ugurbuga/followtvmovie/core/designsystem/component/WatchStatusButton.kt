package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.add_to_list
import followtvmovie.core.designsystem.generated.resources.to_watch
import followtvmovie.core.designsystem.generated.resources.watched
import org.jetbrains.compose.resources.stringResource

@Composable
fun WatchStatusButton(
    currentStatus: WatchStatus?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (text, icon, backgroundColor, contentColor) = when (currentStatus) {
        WatchStatus.WATCH_LATER -> Quadruple(
            stringResource(Res.string.to_watch),
            Icons.Default.Bookmark,
            AccentPink,
            MaterialTheme.colorScheme.onPrimary,
        )
        WatchStatus.WATCHED -> Quadruple(
            stringResource(Res.string.watched),
            Icons.Default.CheckCircle,
            AccentPink,
            MaterialTheme.colorScheme.onPrimary,
        )
        else -> Quadruple(
            stringResource(Res.string.add_to_list),
            Icons.Default.Add,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)

@androidx.compose.ui.tooling.preview.Preview(name = "[Component] [9] [WatchStatusButton] [Light]")
@Composable
fun WatchStatusButtonLightPreview() {
    com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme(
        themeMode = com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode.LIGHT,
    ) {
        Surface {
            WatchStatusButton(
                currentStatus = WatchStatus.WATCH_LATER,
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "[Component] [9] [WatchStatusButton] [Dark]")
@Composable
fun WatchStatusButtonDarkPreview() {
    com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme(
        themeMode = com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode.DARK,
    ) {
        Surface {
            WatchStatusButton(
                currentStatus = null,
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
