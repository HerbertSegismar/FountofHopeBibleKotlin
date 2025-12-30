package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.ui.theme.ThemeColors

@Composable
fun VerseText(
    verse: Verse,
    fontSize: Int,
    showVerseNumbers: Boolean,
    themeColors: ThemeColors,
    onVersePress: ((Verse) -> Unit)?,
    isHighlighted: Boolean,
) {
    val annotatedString = buildAnnotatedString {
        if (showVerseNumbers) {
            withStyle(style = SpanStyle(color = themeColors.verseNumber, fontSize = (fontSize * 0.8).sp)) {
                append("${verse.verse} ")
            }
        }

        val regex = Regex("(<J>.*?</J>)|(<S>.*?</S>)|(<t>.*?</t>)")
        var lastIndex = 0
        regex.findAll(verse.text).forEach { matchResult ->
            val startIndex = matchResult.range.first
            if (startIndex > lastIndex) {
                append(verse.text.substring(lastIndex, startIndex))
            }

            val tag = matchResult.groupValues[1].ifEmpty { matchResult.groupValues[2].ifEmpty { matchResult.groupValues[3] } }
            val content = matchResult.value.replace(Regex("</?[JSt]>"), "")

            when (tag.first()) {
                'J' -> {
                    withStyle(style = SpanStyle(color = themeColors.wordsOfJesus)) {
                        append(content)
                    }
                }
                'S' -> {
                    withStyle(style = SpanStyle(color = themeColors.tagColor, fontSize = (fontSize * 0.5).sp)) {
                        append(content)
                    }
                }
                't' -> {
                    withStyle(style = SpanStyle(color = themeColors.tagColor)) {
                        append(content)
                    }
                }
            }
            lastIndex = matchResult.range.last + 1
        }

        if (lastIndex < verse.text.length) {
            append(verse.text.substring(lastIndex))
        }
    }

    ClickableText(
        text = annotatedString,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSize.sp,
            color = if (isHighlighted) themeColors.highlightText else themeColors.textPrimary
        ),
        onClick = { onVersePress?.invoke(verse) }
    )
}
