package com.example.fountofhopebible.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.model.Verse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val verses: List<Verse> = emptyList(),
    val bookName: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

class HomeViewModel(private val repository: BibleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        loadRandomVerse()
    }

    fun loadRandomVerse() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val verses = repository.getRandomVerses()
                if (verses.isNotEmpty()) {
                    val book = repository.getBooks().find { it.book_number == verses.first().book_number }
                    _uiState.value = HomeUiState(
                        verses = verses,
                        bookName = book?.long_name ?: "Unknown Book",
                        isLoading = false
                    )
                } else {
                    _uiState.value = HomeUiState(isLoading = false, error = "Could not load a verse. Please try again.")
                }
            } catch (_: Exception) {
                _uiState.value = HomeUiState(isLoading = false, error = "Failed to load content. Please try again.")
            }
        }
    }
}
