package com.example.fountofhopebible.model

import java.util.Date

data class ChapterInfo(val chapter: Int, val verseCount: Int)

data class Story(val book_number: Int, val chapter: Int, val verse: Int, val order_if_several: Int, val title: String)

data class SearchOptions(
    val limit: Int? = null,
    val exactMatch: Boolean? = null,
    val caseSensitive: Boolean? = null,
    val wholeWords: Boolean? = null,
    val bookNumbers: List<Int>? = null
)

data class Introduction(val book_number: Int, val introduction: String)

data class DatabaseInfo(val name: String, val value: String)

data class VerseRange(val bookNumber: Int, val chapter: Int, val startVerse: Int, val endVerse: Int)

data class BibleReference(val bookNumber: Int, val bookName: String, val chapter: Int, val startVerse: Int?, val endVerse: Int?)

data class DatabaseMigration(val version: Int, val name: String, val sql: String)

data class DatabaseStats(val bookCount: Int, val verseCount: Int, val storyCount: Int, val introductionCount: Int, val lastUpdated: Date?)

data class ReadingProgress(val bookNumber: Int, val chapter: Int, val verse: Int, val timestamp: Date, val percentage: Float)

data class Bookmark(val id: String, val bookNumber: Int, val chapter: Int, val verse: Int, val title: String, val note: String?, val createdAt: Date, val color: String?)

data class Note(val id: String, val bookNumber: Int, val chapter: Int, val verse: Int, val content: String, val createdAt: Date, val updatedAt: Date)

data class Highlight(val id: String, val bookNumber: Int, val chapter: Int, val verse: Int, val color: String, val createdAt: Date)

data class Settings(
    val fontSize: Int,
    val fontFamily: String,
    val theme: String, // "light", "dark", or "auto"
    val defaultTranslation: String,
    val swipeGestures: Boolean,
    val nightMode: Boolean,
    val lineSpacing: Float
)

data class ApiResponse<T>(val data: T, val success: Boolean, val message: String?)

data class ErrorInfo(val componentStack: String)

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

data class VerseListProps(
    val verses: List<Verse>,
    val loading: Boolean? = null,
    val onVersePress: ((Verse) -> Unit)? = null,
    val onVerseLongPress: ((Verse) -> Unit)? = null,
    val showBookName: Boolean? = null,
    val showVerseNumbers: Boolean? = null,
    val highlightColor: String? = null
)

data class BookListProps(
    val books: List<Book>,
    val onBookPress: (Book) -> Unit,
    val filter: String? = null, // "all", "ot", "nt"
    val showTestamentHeaders: Boolean? = null,
    val grid: Boolean? = null
)

data class ChapterGridProps(
    val book: Book,
    val onChapterPress: (Int) -> Unit,
    val onChapterLongPress: ((Int) -> Unit)? = null,
    val chaptersPerRow: Int? = null,
    val showVerseCounts: Boolean? = null
)

data class BibleEvent(val type: String, val data: Any, val timestamp: Date)

data class AnalyticsEvent(val name: String, val properties: Map<String, Any>? = null)
