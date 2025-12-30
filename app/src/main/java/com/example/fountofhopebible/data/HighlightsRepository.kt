package com.example.fountofhopebible.data

import android.content.Context
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.utils.Storage
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HighlightedVerse(
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val timestamp: Long
)

class HighlightsRepository(private val context: Context) {

    private val _highlightedVerses = MutableStateFlow<Map<String, HighlightedVerse>>(emptyMap())
    val highlightedVerses: StateFlow<Map<String, HighlightedVerse>> = _highlightedVerses.asStateFlow()

    companion object {
        private const val HIGHLIGHTS_STORAGE_KEY = "bible_highlights"
    }

    suspend fun loadHighlights() {
        val typeToken = object : TypeToken<Map<String, HighlightedVerse>>() {}
        val loadedHighlights: Map<String, HighlightedVerse>? = Storage.getItem(context, HIGHLIGHTS_STORAGE_KEY, typeToken)
        _highlightedVerses.value = loadedHighlights ?: emptyMap()
    }

    private fun getVerseKey(bookId: Int, chapter: Int, verse: Int): String {
        return "$bookId-$chapter-$verse"
    }

    suspend fun toggleVerseHighlight(verse: Verse) {
        val key = getVerseKey(verse.book_number, verse.chapter, verse.verse)
        val newHighlights = _highlightedVerses.value.toMutableMap()

        if (newHighlights.containsKey(key)) {
            newHighlights.remove(key)
        } else {
            newHighlights[key] = HighlightedVerse(
                bookId = verse.book_number,
                chapter = verse.chapter,
                verse = verse.verse,
                timestamp = System.currentTimeMillis()
            )
        }
        saveHighlights(newHighlights)
    }

    fun getChapterHighlights(bookId: Int, chapter: Int): List<Int> {
        return _highlightedVerses.value.values
            .filter { it.bookId == bookId && it.chapter == chapter }
            .map { it.verse }
            .sorted()
    }

    suspend fun clearHighlights() {
        saveHighlights(emptyMap())
    }

    private suspend fun saveHighlights(highlights: Map<String, HighlightedVerse>) {
        Storage.setItem(context, HIGHLIGHTS_STORAGE_KEY, highlights)
        _highlightedVerses.value = highlights
    }
}