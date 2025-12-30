package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.ui.hooks.BackgroundTextureState
import com.example.fountofhopebible.ui.theme.ThemeColors

@Composable
fun ChapterView(
    verses: List<Verse>,
    highlightedVerses: List<Int>,
    bookmarkedVerses: List<Int>,
    onVerseClick: (Verse) -> Unit,
    onVerseLongClick: (Verse) -> Unit,
    onTagClick: (String, Verse) -> Unit,
    onTagPress: (String) -> Unit,
    onWordPress: (String) -> Unit,
    backgroundState: BackgroundTextureState,
    fontSize: Float,
    fontFamily: FontFamily?,
    themeColors: ThemeColors,
    modifier: Modifier = Modifier
) {
    BackgroundTexture(
        modifier = modifier.fillMaxSize(),
        source = backgroundState.source,
        overlayColor = backgroundState.overlayColor
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            verses.forEach { verse ->
                VerseItem(
                    verse = verse,
                    isHighlighted = highlightedVerses.contains(verse.verse),
                    isBookmarked = bookmarkedVerses.contains(verse.verse),
                    fontSize = fontSize,
                    fontFamily = fontFamily,
                    themeColors = themeColors,
                    onLongPress = onVerseLongClick,
                    onTagPress = onTagPress,
                    onWordPress = onWordPress,
                    modifier = TODO(),
                    showVerseNumbers = TODO(),
                    onTagClick = TODO(),
                )
            }
        }
    }
}
