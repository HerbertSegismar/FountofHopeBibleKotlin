package com.example.fountofhopebible.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.model.Book
import com.example.fountofhopebible.model.ChapterInfo
import com.example.fountofhopebible.utils.Testament
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NavigationUiState(
    val books: List<Book> = emptyList(),
    val oldTestamentBooks: List<Book> = emptyList(),
    val newTestamentBooks: List<Book> = emptyList(),
    val chapters: List<ChapterInfo> = emptyList(),
    val verses: List<Int> = emptyList(),
    val selectedBook: Book? = null,
    val selectedChapter: Int? = null,
    val selectedVerse: Int? = null,
    val isLoadingBooks: Boolean = false,
    val isLoadingChapters: Boolean = false
)

class NavigationViewModel(private val bibleRepository: BibleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(NavigationUiState())
    val uiState: StateFlow<NavigationUiState> = _uiState.asStateFlow()

    private val chaptersCache = mutableMapOf<Int, List<ChapterInfo>>()

    init {
        loadBooks()
    }

    private fun loadBooks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingBooks = true)
            try {
                val allBooks = bibleRepository.getBooks()
                _uiState.value = _uiState.value.copy(
                    books = allBooks,
                    oldTestamentBooks = allBooks.filter { it.testament == Testament.OT },
                    newTestamentBooks = allBooks.filter { it.testament == Testament.NT },
                    isLoadingBooks = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoadingBooks = false) // Handle error appropriately
            }
        }
    }

    fun selectBook(book: Book) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedBook = book,
                selectedChapter = 1, // Default to chapter 1
                selectedVerse = null,
                chapters = emptyList(),
                verses = emptyList()
            )
            val bookNumber = book.book_number
            if (chaptersCache.containsKey(bookNumber)) {
                _uiState.value = _uiState.value.copy(chapters = chaptersCache.getValue(bookNumber))
            } else {
                _uiState.value = _uiState.value.copy(isLoadingChapters = true)
                try {
                    val chapterCount = bibleRepository.getChapterCount(bookNumber)
                    val chapterInfos = (1..chapterCount).map { ChapterInfo(it, 0) } // Verse counts can be loaded on demand if needed
                    chaptersCache[bookNumber] = chapterInfos
                    _uiState.value = _uiState.value.copy(chapters = chapterInfos, isLoadingChapters = false)
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(isLoadingChapters = false) // Handle error
                }
            }
        }
    }

    fun selectChapter(chapter: Int) {
        viewModelScope.launch {
            val book = _uiState.value.selectedBook ?: return@launch
            _uiState.value = _uiState.value.copy(selectedChapter = chapter, selectedVerse = null)
            try {
                val verses = bibleRepository.getVerses(book.book_number, chapter)
                _uiState.value = _uiState.value.copy(verses = verses.map { it.verse })
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun selectVerse(verse: Int) {
        _uiState.value = _uiState.value.copy(selectedVerse = verse)
    }

    fun reset() {
        _uiState.value = NavigationUiState(
            books = _uiState.value.books, // Keep the loaded books
            oldTestamentBooks = _uiState.value.oldTestamentBooks,
            newTestamentBooks = _uiState.value.newTestamentBooks
        )
    }
}
