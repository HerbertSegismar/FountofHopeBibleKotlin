package com.example.fountofhopebible.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.ui.viewmodels.SearchViewModel
import com.example.fountofhopebible.utils.SearchScope
import com.example.fountofhopebible.utils.defaultSearchScopes

@Composable
fun SearchScreen(
    navController: NavController,
    searchViewModel: SearchViewModel
) {
    val uiState by searchViewModel.uiState.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        SearchBar(uiState.query, searchViewModel::onQueryChange, searchViewModel::search)
        Spacer(modifier = Modifier.height(16.dp))
        ScopeSelector(uiState.scope, searchViewModel::onScopeChange)
        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = uiState.error!!, color = MaterialTheme.colorScheme.error)
                }
            }
            uiState.hasSearched && uiState.results.isEmpty() -> {
                EmptyState(query = uiState.query)
            }
            uiState.hasSearched -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.results) { verse ->
                        SearchResultItem(verse = verse, query = uiState.query)
                    }
                }
            }
            else -> {
                InitialState(onPopularSearch = { query ->
                    searchViewModel.onQueryChange(query)
                    searchViewModel.search()
                })
            }
        }
    }
}

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Search") },
        trailingIcon = {
            IconButton(onClick = onSearch) {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ScopeSelector(scope: SearchScope, onScopeChange: (SearchScope) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(scope.label)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            defaultSearchScopes.forEach { scopeValue ->
                DropdownMenuItem(
                    text = { Text(scopeValue.label) },
                    onClick = {
                        onScopeChange(scopeValue)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchResultItem(verse: Verse, query: String) {
    Card(modifier = Modifier
        .padding(vertical = 8.dp)
        .fillMaxWidth()) {  // FIXED: Added proper chaining of modifiers
        Column(modifier = Modifier.padding(16.dp)) {
            Text("${verse.book_name} ${verse.chapter}:${verse.verse}", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = verse.text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun InitialState(onPopularSearch: (String) -> Unit) {
    val popularTerms = listOf("faith", "love", "hope", "grace", "peace", "joy", "forgiveness", "salvation")
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        Text("Search the Bible", style = MaterialTheme.typography.headlineSmall)
        Text("Enter a word or phrase to find relevant verses", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Popular Searches", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp)) {
            popularTerms.take(4).forEach { term ->
                Button(onClick = { onPopularSearch(term) }) { Text(term) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            popularTerms.takeLast(4).forEach { term ->
                Button(onClick = { onPopularSearch(term) }) { Text(term) }
            }
        }
    }
}

@Composable
private fun EmptyState(query: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        Text("No results found for \"$query\"", style = MaterialTheme.typography.headlineSmall)
        Text("Try different keywords or check spelling", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
}