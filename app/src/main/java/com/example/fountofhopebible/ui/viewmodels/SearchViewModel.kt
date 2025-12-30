package com.example.fountofhopebible.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.utils.SearchScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val scope: SearchScope = SearchScope.WHOLE,
    val results: List<Verse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasSearched: Boolean = false
)

class SearchViewModel(private val bibleRepository: BibleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
    }

    fun onScopeChange(scope: SearchScope) {
        _uiState.value = _uiState.value.copy(scope = scope)
    }

    fun search() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState.query.isBlank()) {
                _uiState.value = currentState.copy(results = emptyList(), hasSearched = true)
                return@launch
            }

            _uiState.value = currentState.copy(isLoading = true, error = null, hasSearched = true)

            try {
                val results = bibleRepository.searchVerses(currentState.query, currentState.scope)
                _uiState.value = _uiState.value.copy(results = results, isLoading = false)
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to perform search", isLoading = false)
            }
        }
    }

    @Suppress("unused")
    fun clear() {
        _uiState.value = SearchUiState()
    }
}
