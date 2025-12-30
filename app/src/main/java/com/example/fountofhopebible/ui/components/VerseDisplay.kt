package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.ui.theme.ThemeColors

private const val TAG_ANNOTATION = "TAG"
private const val WORD_ANNOTATION = "WORD"

@Composable
fun VerseDisplay(
    verse: Verse,
    fontSize: Float,
    themeColors: ThemeColors,
    fontFamily: androidx.compose.ui.text.font.FontFamily?,
    onTagPress: (String) -> Unit,
    onWordPress: (String) -> Unit,
    textColor: Color,
    prefix: AnnotatedString? = null,
    highlight: String? = null
) {
    val annotatedString = remember(verse.text, highlight, themeColors, fontSize, fontFamily, textColor) {
        buildAnnotatedString {
            prefix?.let { append(it) }

            val regex = Regex("(<J>.*?</J>)|(<S>.*?</S>)|(<t>.*?</t>)|(<n>.*?</n>)|([ⓐ-ⓩ])|([a-zA-Z'-]+)|([^a-zA-Z<ⓐ-ⓩ\\s]+)|(\\s+)")

            regex.findAll(verse.text).forEach { matchResult ->
                val (jTag, sTag, tTag, nTag, encircled, word, punctuation, whitespace) = matchResult.destructured

                when {
                    jTag.isNotEmpty() -> {
                        withStyle(style = SpanStyle(color = themeColors.wordsOfJesus)) {
                            append(jTag.removeTags("J"))
                        }
                    }
                    sTag.isNotEmpty() -> {
                        pushStringAnnotation(tag = TAG_ANNOTATION, annotation = sTag.removeTags("S"))
                        withStyle(style = SpanStyle(color = themeColors.tagColor, fontWeight = FontWeight.Bold, fontSize = (fontSize * 0.8).sp)) {
                            append(sTag.removeTags("S"))
                        }
                        pop()
                    }
                    tTag.isNotEmpty() -> {
                        withStyle(style = SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(tTag.removeTags("t"))
                        }
                    }
                    nTag.isNotEmpty() -> {
                        // Notes are handled in the header part, so we just strip the tags here
                        append(nTag.removeTags("n"))
                    }
                    encircled.isNotEmpty() -> {
                        withStyle(style = SpanStyle(fontSize = (fontSize * 1.2).sp)) {
                            append(" $encircled ")
                        }
                    }
                    word.isNotEmpty() -> {
                        pushStringAnnotation(tag = WORD_ANNOTATION, annotation = word)
                        if (highlight != null && word.equals(highlight, ignoreCase = true)) {
                            withStyle(style = SpanStyle(background = themeColors.searchHighlightBg)) {
                                append(word)
                            }
                        } else {
                            append(word)
                        }
                        pop()
                    }
                    punctuation.isNotEmpty() -> append(punctuation)
                    whitespace.isNotEmpty() -> append(whitespace)
                }
            }
        }
    }

    ClickableText(
        text = annotatedString,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 1.5).sp,
            fontFamily = fontFamily,
            color = textColor
        ),
        onClick = { offset ->
            annotatedString.getStringAnnotations(TAG_ANNOTATION, start = offset, end = offset)
                .firstOrNull()?.let { annotation -> onTagPress(annotation.item) }

            annotatedString.getStringAnnotations(WORD_ANNOTATION, start = offset, end = offset)
                .firstOrNull()?.let { annotation -> onWordPress(annotation.item) }
        }
    )
}

private fun String.removeTags(tag: String) = this.removePrefix("<$tag>").removeSuffix("</$tag>")
