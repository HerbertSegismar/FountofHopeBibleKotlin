package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.ui.theme.getThemeColors
import com.example.fountofhopebible.ui.viewmodels.SettingsViewModel

@Composable
fun VerseViewEnhanced(
    verses: List<Verse>,
    bookName: String,
    chapterNumber: Int,
    settingsViewModel: SettingsViewModel, // Pass the ViewModel
    onVersePress: ((Verse) -> Unit)? = null,
    highlight: String? = null
) {
    val theme by settingsViewModel.theme.collectAsState()
    val colorScheme by settingsViewModel.colorScheme.collectAsState()
    val customColor by settingsViewModel.customColor.collectAsState()
    val fontSize by settingsViewModel.fontSize.collectAsState()

    val themeColors = getThemeColors(
        theme = theme,
        colorScheme = colorScheme,
        customColor = customColor
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            // Header
            Row(modifier = Modifier.padding(8.dp)) {
                Text("$bookName $chapterNumber", style = MaterialTheme.typography.titleMedium)
            }

            // Verses
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                verses.forEach { verse ->
                    VerseText(
                        verse = verse,
                        fontSize = fontSize,
                        showVerseNumbers = true,
                        themeColors = themeColors,
                        onVersePress = onVersePress,
                        isHighlighted = highlight == verse.verse.toString(),
                    )
                }
            }
        }
    }
}
