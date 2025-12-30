package com.example.fountofhopebible.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.data.BookmarksRepository
import com.example.fountofhopebible.model.Bookmark
import com.example.fountofhopebible.model.Verse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookmarksUiState(
    val bookmarks: List<Pair<Bookmark, Verse>> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class BookmarksViewModel(
    private val bibleRepository: BibleRepository,
    private val bookmarksRepository: BookmarksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookmarksUiState())
    val uiState: StateFlow<BookmarksUiState> = _uiState.asStateFlow()

    init {
        loadBookmarksAndVerses()
    }

    private fun loadBookmarksAndVerses() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            bookmarksRepository.loadBookmarks()

            bookmarksRepository.bookmarks.collect { bookmarks ->
                val verseDetails = bookmarks.mapNotNull { bookmark ->
                    bibleRepository.getVerse(bookmark.bookNumber, bookmark.chapter, bookmark.verse)?.let { verse ->
                        bookmark to verse
                    }
                }
                _uiState.value = BookmarksUiState(bookmarks = verseDetails, isLoading = false)
            }
        }
    }

    fun addBookmark(verse: Verse) {
        viewModelScope.launch {
            bookmarksRepository.addBookmark(verse)
        }
    }

    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch {
            bookmarksRepository.removeBookmark(bookmarkId)
        }
    }

    fun updateBookmark(bookmarkId: String, updates: Map<String, Any>) {
        viewModelScope.launch {
            bookmarksRepository.updateBookmark(bookmarkId, updates)
        }
    }

    fun isBookmarked(verse: Verse): Boolean {
        return bookmarksRepository.isBookmarked(verse)
    }

    fun refresh() {
        loadBookmarksAndVerses()
    }
}
