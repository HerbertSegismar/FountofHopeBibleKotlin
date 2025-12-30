package com.example.fountofhopebible.data

import android.content.Context
import com.example.fountofhopebible.model.Bookmark
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.utils.Storage
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

class BookmarksRepository(private val context: Context) {

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    companion object {
        private const val BOOKMARKS_KEY = "bookmarks"
    }

    suspend fun loadBookmarks() {
        val typeToken = object : TypeToken<List<Bookmark>>() {}
        val loadedBookmarks: List<Bookmark>? = Storage.getItem(context, BOOKMARKS_KEY, typeToken)
        _bookmarks.value = loadedBookmarks ?: emptyList()
    }

    private fun getBookmarkId(verse: Verse): String {
        return "${verse.book_number}-${verse.chapter}-${verse.verse}"
    }

    fun isBookmarked(verse: Verse): Boolean {
        val id = getBookmarkId(verse)
        return _bookmarks.value.any { it.id == id }
    }

    suspend fun toggleVerseBookmark(verse: Verse) {
        if (isBookmarked(verse)) {
            removeBookmark(getBookmarkId(verse))
        } else {
            addBookmark(verse)
        }
    }

    fun getChapterBookmarks(bookId: Int, chapter: Int): List<Int> {
        return _bookmarks.value
            .filter { it.bookNumber == bookId && it.chapter == chapter }
            .map { it.verse }
    }

    suspend fun addBookmark(verse: Verse) {
        if (isBookmarked(verse)) return

        val newBookmark = Bookmark(
            id = getBookmarkId(verse),
            bookNumber = verse.book_number,
            chapter = verse.chapter,
            verse = verse.verse,
            title = verse.text.take(50) + if (verse.text.length > 50) "..." else "",
            createdAt = Date(),
            note = null,
            color = "#3B82F6"
        )
        val updatedList = _bookmarks.value + newBookmark
        saveBookmarks(updatedList)
    }

    suspend fun removeBookmark(id: String) {
        val updatedList = _bookmarks.value.filter { it.id != id }
        saveBookmarks(updatedList)
    }

    suspend fun updateBookmark(id: String, updates: Map<String, Any>) {
        val updatedList = _bookmarks.value.map { bookmark ->
            if (bookmark.id == id) {
                var newBookmark = bookmark
                updates.forEach { (key, value) ->
                    when (key) {
                        "title" -> newBookmark = newBookmark.copy(title = value as String)
                        "note" -> newBookmark = newBookmark.copy(note = value as String?)
                        "color" -> newBookmark = newBookmark.copy(color = value as String?)
                    }
                }
                newBookmark
            } else {
                bookmark
            }
        }
        saveBookmarks(updatedList)
    }

    private suspend fun saveBookmarks(bookmarks: List<Bookmark>) {
        Storage.setItem(context, BOOKMARKS_KEY, bookmarks)
        _bookmarks.value = bookmarks
    }
}