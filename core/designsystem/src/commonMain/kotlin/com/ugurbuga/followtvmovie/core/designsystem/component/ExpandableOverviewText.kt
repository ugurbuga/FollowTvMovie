package com.ugurbuga.followtvmovie.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.followtvmovie.core.designsystem.theme.FollowTvMovieTheme
import com.ugurbuga.followtvmovie.core.designsystem.theme.ThemeMode
import followtvmovie.core.designsystem.generated.resources.Res
import followtvmovie.core.designsystem.generated.resources.read_less
import followtvmovie.core.designsystem.generated.resources.read_more
import org.jetbrains.compose.resources.stringResource

@Composable
fun ExpandableOverviewText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 3,
) {
    if (text.isBlank()) return

    var isExpanded by remember { mutableStateOf(false) }
    var isOverflowed by remember { mutableStateOf(false) }
    var cutText by remember(text) { mutableStateOf<String?>(null) }

    val readMoreText = stringResource(Res.string.read_more)
    val readLessText = stringResource(Res.string.read_less)
    val primaryColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)

    val interactionSource = remember { MutableInteractionSource() }

    val displayText = remember(isExpanded, isOverflowed, cutText, readMoreText, readLessText, primaryColor, textColor, text) {
        if (isExpanded) {
            buildAnnotatedString {
                withStyle(SpanStyle(color = textColor)) {
                    append(text)
                    append(" ")
                }
                withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.Bold)) {
                    append(readLessText)
                }
            }
        } else if (isOverflowed && cutText != null) {
            buildAnnotatedString {
                withStyle(SpanStyle(color = textColor)) {
                    append(cutText)
                    append("... ")
                }
                withStyle(SpanStyle(color = primaryColor, fontWeight = FontWeight.Bold)) {
                    append(readMoreText)
                }
            }
        } else {
            buildAnnotatedString {
                withStyle(SpanStyle(color = textColor)) {
                    append(text)
                }
            }
        }
    }

    Text(
        text = displayText,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        maxLines = if (isExpanded) Int.MAX_VALUE else maxLines,
        overflow = TextOverflow.Clip,
        onTextLayout = { textLayoutResult ->
            if (!isExpanded && cutText == null) {
                if (textLayoutResult.hasVisualOverflow) {
                    isOverflowed = true
                    val lastLine = textLayoutResult.lineCount - 1
                    val visibleEnd = textLayoutResult.getLineEnd(lineIndex = lastLine, visibleEnd = true)
                    val buffer = readMoreText.length + 6
                    val cutIndex = maxOf(0, visibleEnd - buffer)
                    cutText = text.take(cutIndex).trimEnd()
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isOverflowed || isExpanded) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { isExpanded = !isExpanded },
                    )
                } else {
                    Modifier
                }
            ),
    )
}

@Preview(name = "[Component] [4] [ExpandableOverviewText] [Light]")
@Composable
fun ExpandableOverviewTextLightPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            ExpandableOverviewText(
                text = "Batman raises the stakes in his war on crime. With the help of Lt. Jim Gordon and District Attorney Harvey Dent, Batman sets out to dismantle the remaining criminal organizations that plague the streets. The partnership proves to be effective, but they soon find themselves prey to a reign of chaos unleashed by a rising criminal mastermind known to the terrified citizens of Gotham as the Joker.",
            )
        }
    }
}

@Preview(name = "[Component] [4] [ExpandableOverviewText] [Dark]")
@Composable
fun ExpandableOverviewTextDarkPreview() {
    FollowTvMovieTheme(themeMode = ThemeMode.DARK) {
        Box(modifier = Modifier.padding(16.dp)) {
            ExpandableOverviewText(
                text = "Batman raises the stakes in his war on crime. With the help of Lt. Jim Gordon and District Attorney Harvey Dent, Batman sets out to dismantle the remaining criminal organizations that plague the streets. The partnership proves to be effective, but they soon find themselves prey to a reign of chaos unleashed by a rising criminal mastermind known to the terrified citizens of Gotham as the Joker.",
            )
        }
    }
}
