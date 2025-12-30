package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.data.BookmarksRepository
import com.example.fountofhopebible.data.HighlightsRepository
import com.example.fountofhopebible.data.SettingsRepository
import com.example.fountofhopebible.model.Book
import com.example.fountofhopebible.ui.viewmodels.NavigationViewModel
import com.example.fountofhopebible.ui.viewmodels.ViewModelFactory

@Composable
fun NavigationModal(
    navController: NavController,
    onDismiss: () -> Unit,
    navigationViewModel: NavigationViewModel = viewModel(
        factory = ViewModelFactory(
            context = LocalContext.current,
            bibleRepository = BibleRepository(LocalContext.current, "kj2.sqlite3"),
            bookmarksRepository = BookmarksRepository(LocalContext.current),
            settingsRepository = SettingsRepository(LocalContext.current),
            highlightsRepository = HighlightsRepository(LocalContext.current)
        )
    )
) {
    val uiState by navigationViewModel.uiState.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (uiState.isLoadingBooks) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    BookSelection(uiState.oldTestamentBooks, uiState.newTestamentBooks, navigationViewModel::selectBook)

                    uiState.selectedBook?.let {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(it.long_name, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.isLoadingChapters) {
                            CircularProgressIndicator()
                        } else {
                            ChapterSelection(uiState.chapters, navigationViewModel::selectChapter)
                        }

                        uiState.selectedChapter?.let { chapterNumber ->
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Chapter $chapterNumber", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))

                            VerseSelection(uiState.verses, navigationViewModel::selectVerse) { verse ->
                                val book = uiState.selectedBook!!
                                val chapter = uiState.selectedChapter!!
                                navController.navigate("reader/${book.book_number}/$chapter/${book.long_name}?verse=$verse")
                                onDismiss()
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navigationViewModel.reset() }) { Text("Back") }
            }
        }
    }
}

@Composable
private fun BookSelection(oldTestament: List<Book>, newTestament: List<Book>, onBookSelected: (Book) -> Unit) {
    Column {
        Text("Old Testament", style = MaterialTheme.typography.titleLarge)
        LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 100.dp)) {
            items(oldTestament) {
                Card(modifier = Modifier.padding(4.dp).clickable { onBookSelected(it) }) {
                    Text(it.short_name, modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("New Testament", style = MaterialTheme.typography.titleLarge)
        LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 100.dp)) {
            items(newTestament) {
                Card(modifier = Modifier.padding(4.dp).clickable { onBookSelected(it) }) {
                    Text(it.short_name, modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ChapterSelection(chapters: List<com.example.fountofhopebible.model.ChapterInfo>, onChapterSelected: (Int) -> Unit) {
    LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 50.dp)) {
        items(chapters) {
            Card(modifier = Modifier.padding(4.dp).clickable { onChapterSelected(it.chapter) }) {
                Text(it.chapter.toString(), modifier = Modifier.padding(8.dp))
            }
        }
    }
}

@Composable
private fun VerseSelection(verses: List<Int>, onVerseSelected: (Int) -> Unit, onGoToVerse: (Int) -> Unit) {
    LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 50.dp)) {
        items(verses) {
            Card(modifier = Modifier.padding(4.dp).clickable { onVerseSelected(it); onGoToVerse(it) }) {
                Text(it.toString(), modifier = Modifier.padding(8.dp))
            }
        }
    }
}
