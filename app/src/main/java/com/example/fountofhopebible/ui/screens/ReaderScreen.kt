package com.example.fountofhopebible.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fountofhopebible.ui.components.ChapterView
import com.example.fountofhopebible.ui.components.EnhancedModal
import com.example.fountofhopebible.ui.components.NavigationModal
import com.example.fountofhopebible.ui.hooks.useBackgroundTexture
import com.example.fountofhopebible.ui.theme.getThemeColors
import com.example.fountofhopebible.ui.viewmodels.EnhancedModalViewModel
import com.example.fountofhopebible.ui.viewmodels.ReaderViewModel
import com.example.fountofhopebible.ui.viewmodels.SettingsViewModel
import com.example.fountofhopebible.utils.getAppFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    navController: NavController,
    readerViewModel: ReaderViewModel,
    enhancedModalViewModel: EnhancedModalViewModel,
    settingsViewModel: SettingsViewModel,
    verse: Int?
) {
    val uiState by readerViewModel.uiState.collectAsState()
    var showNavigationModal by remember { mutableStateOf(false) }
    val backgroundState = useBackgroundTexture()

    val fontSize by settingsViewModel.fontSize.collectAsState()
    val fontFamilyState by settingsViewModel.fontFamily.collectAsState()
    val appFontFamily = getAppFontFamily(fontFamilyState)
    val theme by settingsViewModel.theme.collectAsState()
    val colorScheme by settingsViewModel.colorScheme.collectAsState()
    val customColor by settingsViewModel.customColor.collectAsState()
    val themeColors = getThemeColors(theme, colorScheme, customColor)

    if (showNavigationModal) {
        NavigationModal(navController = navController, onDismiss = { showNavigationModal = false })
    }

    EnhancedModal(viewModel = enhancedModalViewModel)

    Scaffold(
        topBar = {
            AnimatedVisibility(visible = !uiState.isFullScreen) {
                TopAppBar(
                    title = { 
                        Row(modifier = Modifier.clickable { showNavigationModal = true }) {
                            Text("${uiState.bookName} ${uiState.chapter}") 
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.error != null) {
                Text(text = uiState.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    ChapterView(
                        verses = uiState.verses,
                        highlightedVerses = uiState.highlightedVerses,
                        bookmarkedVerses = uiState.bookmarkedVerses,
                        onVerseClick = { v -> readerViewModel.toggleVerseHighlight(v) },
                        onVerseLongClick = { v -> readerViewModel.toggleVerseBookmark(v) },
                        onTagClick = { tag, v -> enhancedModalViewModel.openCommentary(tag, v) },
                        onTagPress = { tag -> enhancedModalViewModel.openWord(tag) },
                        onWordPress = { word -> enhancedModalViewModel.openWord(word) },
                        backgroundState = backgroundState,
                        fontSize = fontSize.toFloat(),
                        fontFamily = appFontFamily,
                        themeColors = themeColors,
                        modifier = Modifier.weight(1f)
                    )
                    if (uiState.showMultiVersion) {
                        ChapterView(
                            verses = uiState.secondaryVerses,
                            highlightedVerses = uiState.highlightedVerses, // Assuming same highlights for now
                            bookmarkedVerses = uiState.bookmarkedVerses,
                            onVerseClick = { v -> readerViewModel.toggleVerseHighlight(v) },
                            onVerseLongClick = { v -> readerViewModel.toggleVerseBookmark(v) },
                            onTagClick = { tag, v -> enhancedModalViewModel.openCommentary(tag, v) },
                            onTagPress = { tag -> enhancedModalViewModel.openWord(tag) },
                            onWordPress = { word -> enhancedModalViewModel.openWord(word) },
                            backgroundState = backgroundState,
                            fontSize = fontSize.toFloat(),
                            fontFamily = appFontFamily,
                            themeColors = themeColors,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FloatingActionButton(
                        onClick = { if (uiState.chapter > 1) readerViewModel.goToPreviousChapter() },
                        modifier = Modifier.padding(start = 16.dp),
                        content = { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Chapter") },
                    )
                    FloatingActionButton(
                        onClick = { readerViewModel.toggleFullScreen() },
                        content = {
                            if (uiState.isFullScreen) {
                                Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Fullscreen")
                            } else {
                                Icon(Icons.Default.Fullscreen, contentDescription = "Enter Fullscreen")
                            }
                        }
                    )
                    FloatingActionButton(
                        onClick = { readerViewModel.toggleMultiVersion() },
                        content = { Text("Multi") }
                    )
                    FloatingActionButton(
                        onClick = { if (uiState.chapter < uiState.maxChapter) readerViewModel.goToNextChapter() },
                        modifier = Modifier.padding(end = 16.dp),
                        content = { Icon(Icons.Default.ChevronRight, contentDescription = "Next Chapter") },
                    )
                }
            }
        }
    }
}
