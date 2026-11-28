package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.followtvmovie.core.designsystem.theme.AccentPink
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import com.ugurbuga.followtvmovie.core.domain.favorite.WatchStatus
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.remove_from_list
import followtvmovie.core.designsystem.generated.resources.select_status
import followtvmovie.core.designsystem.generated.resources.to_watch
import followtvmovie.core.designsystem.generated.resources.watched
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchStatusBottomSheet(
    currentStatus: WatchStatus?,
    onDismissRequest: () -> Unit,
    onStatusSelected: (WatchStatus) -> Unit,
    onRemoveSelected: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        WatchStatusBottomSheetContent(
            currentStatus = currentStatus,
            onStatusSelected = { status ->
                onStatusSelected(status)
                onDismissRequest()
            },
            onRemoveSelected = onRemoveSelected?.let { removeAction ->
                {
                    removeAction()
                    onDismissRequest()
                }
            },
        )
    }
}

@Composable
fun WatchStatusBottomSheetContent(
    currentStatus: WatchStatus?,
    onStatusSelected: (WatchStatus) -> Unit,
    onRemoveSelected: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.select_status),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        // Option 1: İzleyeceğim (Watch Later)
        WatchStatusItem(
            title = stringResource(Res.string.to_watch),
            icon = Icons.Default.Bookmark,
            isSelected = currentStatus == WatchStatus.WATCH_LATER,
            onClick = { onStatusSelected(WatchStatus.WATCH_LATER) },
        )

        // Option 2: İzledim (Watched)
        WatchStatusItem(
            title = stringResource(Res.string.watched),
            icon = Icons.Default.CheckCircle,
            isSelected = currentStatus == WatchStatus.WATCHED,
            onClick = { onStatusSelected(WatchStatus.WATCHED) },
        )

        // Option 3: Listeden Çıkar (Remove from list)
        if (currentStatus != null && onRemoveSelected != null) {
            Spacer(Modifier.height(4.dp))
            WatchStatusItem(
                title = stringResource(Res.string.remove_from_list),
                icon = Icons.Default.DeleteOutline,
                isSelected = false,
                isDestructive = true,
                onClick = onRemoveSelected,
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WatchStatusItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
) {
    val backgroundColor = when {
        isSelected -> AccentPink.copy(alpha = 0.15f)
        isDestructive -> MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    val contentColor = when {
        isSelected -> AccentPink
        isDestructive -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = title,
                color = contentColor,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Preview(name = "[Component] [8] [WatchStatusBottomSheet] [Light]")
@Composable
fun WatchStatusBottomSheetLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Surface {
            WatchStatusBottomSheetContent(
                currentStatus = WatchStatus.WATCH_LATER,
                onStatusSelected = {},
                onRemoveSelected = {},
            )
        }
    }
}

@Preview(name = "[Component] [8] [WatchStatusBottomSheet] [Dark]")
@Composable
fun WatchStatusBottomSheetDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Surface {
            WatchStatusBottomSheetContent(
                currentStatus = WatchStatus.WATCHED,
                onStatusSelected = {},
                onRemoveSelected = {},
            )
        }
    }
}
