package com.example.fountofhopebible.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.data.BookmarksRepository
import com.example.fountofhopebible.data.HighlightsRepository
import com.example.fountofhopebible.model.Verse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReaderUiState(
    val verses: List<Verse> = emptyList(),
    val secondaryVerses: List<Verse> = emptyList(),
    val bookName: String = "",
    val chapter: Int = 1,
    val maxChapter: Int = 0,
    val targetVerse: Int? = null,
    val highlightedVerses: List<Int> = emptyList(),
    val bookmarkedVerses: List<Int> = emptyList(),
    val isLoading: Boolean = true,
    val isSecondaryLoading: Boolean = false,
    val isFullScreen: Boolean = false,
    val showMultiVersion: Boolean = false,
    val secondaryDbName: String? = null,
    val error: String? = null
)

class ReaderViewModel(
    private val bibleRepository: BibleRepository,
    private val highlightsRepository: HighlightsRepository,
    private val bookmarksRepository: BookmarksRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    private var bookId: Int = savedStateHandle["bookId"] ?: 1

    init {
        val initialChapter: Int = savedStateHandle["chapter"] ?: 1
        val initialBookName: String = savedStateHandle["bookName"] ?: "Genesis"
        val initialVerse: Int? = savedStateHandle.get<Int>("verse").takeIf { it != -1 }
        _uiState.value = _uiState.value.copy(bookName = initialBookName, targetVerse = initialVerse)
        loadChapter(initialChapter)

        viewModelScope.launch {
            highlightsRepository.loadHighlights()
            highlightsRepository.highlightedVerses.collect {
                _uiState.value = _uiState.value.copy(highlightedVerses = highlightsRepository.getChapterHighlights(bookId, _uiState.value.chapter))
            }
        }

        viewModelScope.launch {
            bookmarksRepository.loadBookmarks()
            bookmarksRepository.bookmarks.collect {
                _uiState.value = _uiState.value.copy(bookmarkedVerses = bookmarksRepository.getChapterBookmarks(bookId, _uiState.value.chapter))
            }
        }
    }

    fun loadChapter(chapter: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val verses = bibleRepository.getVerses(bookId, chapter)
                val maxChapter = bibleRepository.getChapterCount(bookId)
                _uiState.value = _uiState.value.copy(
                    verses = verses,
                    chapter = chapter,
                    maxChapter = maxChapter,
                    isLoading = false,
                    highlightedVerses = highlightsRepository.getChapterHighlights(bookId, chapter),
                    bookmarkedVerses = bookmarksRepository.getChapterBookmarks(bookId, chapter)
                )
                if (_uiState.value.showMultiVersion) {
                    loadSecondaryChapter(chapter)
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Failed to load chapter.")
            }
        }
    }

    private fun loadSecondaryChapter(chapter: Int) {
        val secondaryDb = _uiState.value.secondaryDbName ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSecondaryLoading = true)
            try {
                val secondaryBibleRepository = BibleRepository(bibleRepository.dbManager, secondaryDb)
                val verses = secondaryBibleRepository.getVerses(bookId, chapter)
                _uiState.value = _uiState.value.copy(secondaryVerses = verses, isSecondaryLoading = false)
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(isSecondaryLoading = false, error = "Failed to load secondary chapter.")
            }
        }
    }

    fun goToNextChapter() {
        val currentChapter = _uiState.value.chapter
        if (currentChapter < _uiState.value.maxChapter) {
            loadChapter(currentChapter + 1)
        }
    }

    fun goToPreviousChapter() {
        val currentChapter = _uiState.value.chapter
        if (currentChapter > 1) {
            loadChapter(currentChapter - 1)
        }
    }

    fun toggleMultiVersion() {
        val show = !_uiState.value.showMultiVersion
        _uiState.value = _uiState.value.copy(showMultiVersion = show)
        if (show) {
            loadSecondaryChapter(_uiState.value.chapter)
        }
    }

    fun setSecondaryVersion(dbName: String) {
        _uiState.value = _uiState.value.copy(secondaryDbName = dbName)
        if (_uiState.value.showMultiVersion) {
            loadSecondaryChapter(_uiState.value.chapter)
        }
    }

    fun toggleFullScreen() {
        _uiState.value = _uiState.value.copy(isFullScreen = !_uiState.value.isFullScreen)
    }

    fun toggleVerseHighlight(verse: Verse) {
        viewModelScope.launch {
            highlightsRepository.toggleVerseHighlight(verse)
        }
    }

    fun toggleVerseBookmark(verse: Verse) {
        viewModelScope.launch {
            bookmarksRepository.toggleVerseBookmark(verse)
        }
    }
}
