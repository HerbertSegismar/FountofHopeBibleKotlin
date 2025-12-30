package com.example.fountofhopebible.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.ui.viewmodels.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel
) {
    val uiState by homeViewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (uiState.error != null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = uiState.error!!)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Fount of Hope Bible App", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))
            VerseView(verses = uiState.verses, bookName = uiState.bookName, navController = navController)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = { homeViewModel.loadRandomVerse() }) {
                Text("Refresh")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate("search") }) {
                Text("Search Bible")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { navController.navigate("bookmarks") }) {
                Text("Browse Bookmarks")
            }
        }
    }
}

@Composable
fun VerseView(verses: List<Verse>, bookName: String, navController: NavController) {
    if (verses.isNotEmpty()) {
        val firstVerse = verses.first()
        val lastVerse = verses.last()
        val reference = if (verses.size > 1) {
            "$bookName ${firstVerse.chapter}:${firstVerse.verse}-${lastVerse.verse}"
        } else {
            "$bookName ${firstVerse.chapter}:${firstVerse.verse}"
        }

        Card(
            modifier = Modifier.padding(8.dp).clickable {
                navController.navigate("reader/${firstVerse.book_number}/${firstVerse.chapter}/${bookName}?verse=${firstVerse.verse}")
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = verses.joinToString(separator = " ") { "[${it.verse}] ${it.text}" },
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = reference,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}
