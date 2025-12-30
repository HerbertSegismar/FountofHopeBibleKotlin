package com.example.fountofhopebible.utils

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

const val BIBLE_REF_ANNOTATION = "BIBLE_REF"
const val WORD_ANNOTATION = "WORD_DEF"

fun parseTextForAnnotations(
    text: String,
    themeColors: ColorScheme,
): AnnotatedString {
    return buildAnnotatedString {
        // This is a simplified version of the regex from the original code.
        // A full implementation would require a more robust parsing engine.
        val regex = Regex("([A-Za-z]+)\\s*(\\d+):(\\d+)")
        var lastIndex = 0

        regex.findAll(text).forEach { matchResult ->
            val book = matchResult.groupValues[1]
            val chapter = matchResult.groupValues[2]
            val verse = matchResult.groupValues[3]
            val startIndex = matchResult.range.first
            val endIndex = matchResult.range.last + 1

            if (startIndex > lastIndex) {
                append(text.substring(lastIndex, startIndex))
            }

            pushStringAnnotation(
                tag = BIBLE_REF_ANNOTATION,
                annotation = "$book $chapter:$verse"
            )
            withStyle(style = SpanStyle(color = themeColors.primary, textDecoration = TextDecoration.Underline)) {
                append(matchResult.value)
            }
            pop()

            lastIndex = endIndex
        }

        if (lastIndex < text.length) {
            append(text.substring(lastIndex))
        }
    }
}
