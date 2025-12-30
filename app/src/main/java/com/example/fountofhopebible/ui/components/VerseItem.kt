package com.example.fountofhopebible.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.ui.theme.ThemeColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VerseItem(
    verse: Verse,
    isHighlighted: Boolean,
    isBookmarked: Boolean,
    fontSize: Float,
    fontFamily: FontFamily?,
    themeColors: ThemeColors,
    onLongPress: (Verse) -> Unit,
    onTagPress: (String) -> Unit,
    onWordPress: (String) -> Unit,
    modifier: Modifier = Modifier,
    showVerseNumbers: Boolean = true,
    onTagClick: (String, Verse) -> Unit
) {
    val fadeAnim = remember { Animatable(0f) }

    LaunchedEffect(isHighlighted, isBookmarked) {
        if (isHighlighted && !isBookmarked) {
            fadeAnim.snapTo(1f)
            delay(1000)
            fadeAnim.animateTo(0f, animationSpec = tween(durationMillis = 5000))
        } else {
            fadeAnim.snapTo(0f)
        }
    }

    val backgroundColor = if (isBookmarked) themeColors.highlightBg else Color.Transparent
    val animatedColor = themeColors.highlightBg.copy(alpha = fadeAnim.value)

    val verseNumberStyle = SpanStyle(
        color = if (isHighlighted) themeColors.highlightIcon else themeColors.verseNumber,
        fontSize = (fontSize * 0.8).sp,
        fontWeight = FontWeight.Bold
    )

    val prefix = if(showVerseNumbers) buildAnnotatedString {
        withStyle(verseNumberStyle) {
            append("${verse.verse} ")
        }
    } else null

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .background(animatedColor)
            .combinedClickable(
                onClick = { onWordPress(verse.text) }, // Simplified
                onLongClick = { onLongPress(verse) }
            )
            .padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        VerseDisplay(
            verse = verse,
            fontSize = fontSize,
            themeColors = themeColors,
            fontFamily = fontFamily,
            onTagPress = { onTagPress(it) },
            onWordPress = onWordPress,
            textColor = if (isHighlighted) themeColors.highlightText else themeColors.textPrimary,
            prefix = prefix
        )
    }
}
