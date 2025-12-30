package com.example.fountofhopebible.data

import android.content.Context
import android.database.Cursor
import com.example.fountofhopebible.model.Book
import com.example.fountofhopebible.model.Verse
import com.example.fountofhopebible.utils.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.random.Random

class DatabaseManager(val context: Context) {
    private val openDatabases = mutableMapOf<String, DatabaseHelper>()

    fun getDatabase(dbName: String): DatabaseHelper {
        return openDatabases.getOrPut(dbName) { DatabaseHelper(context, dbName) }
    }

    fun closeDatabase(dbName: String) {
        openDatabases.remove(dbName)?.close()
    }

    fun closeAll() {
        openDatabases.values.forEach { it.close() }
        openDatabases.clear()
    }
}

class BibleRepository {
    val dbManager: DatabaseManager
    private var dbName: String
    private var dbHelper: DatabaseHelper

    private val bookCache = mutableMapOf<Int, Book>()
    private val chapterCountCache = mutableMapOf<Int, Int>()

    constructor(context: Context, dbName: String) {
        this.dbName = dbName
        this.dbManager = DatabaseManager(context)
        this.dbHelper = this.dbManager.getDatabase(dbName)
    }

    constructor(dbManager: DatabaseManager, dbName: String) {
        this.dbName = dbName
        this.dbManager = dbManager
        this.dbHelper = this.dbManager.getDatabase(dbName)
    }

    suspend fun switchVersion(newDbName: String) {
        dbName = newDbName
        dbHelper = dbManager.getDatabase(newDbName)
        bookCache.clear()
        chapterCountCache.clear()
    }

    suspend fun searchVerses(
        query: String,
        scope: SearchScope,
        bookNumber: Int? = null
    ): List<Verse> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val verses = mutableListOf<Verse>()

        var selection = "${DatabaseHelper.COLUMN_TEXT} LIKE ?"
        val selectionArgs = mutableListOf("%$query%")

        if (bookNumber != null) {
            selection += " AND ${DatabaseHelper.COLUMN_BOOK_ID} = ?"
            selectionArgs.add(bookNumber.toString())
        } else {
            SCOPE_RANGES[scope]?.let {
                selection += " AND ${DatabaseHelper.COLUMN_BOOK_ID} BETWEEN ? AND ?"
                selectionArgs.add(it.first.toString())
                selectionArgs.add(it.last.toString())
            }
        }

        val cursor = db.query(
            DatabaseHelper.TABLE_VERSES,
            null,
            selection,
            selectionArgs.toTypedArray(),
            null,
            null,
            null
        )

        cursor.use { c ->
            while (c.moveToNext()) {
                verses.add(c.toVerse())
            }
        }
        verses
    }

    suspend fun getRandomVerses(range: Int = 5): List<Verse> = withContext(Dispatchers.IO) {
        val books = getBooks()
        if (books.isEmpty()) {
            return@withContext emptyList()
        }

        val randomBook = books.random()
        val chapterCount = getChapterCount(randomBook.book_number)
        if (chapterCount == 0) {
            return@withContext emptyList()
        }

        val randomChapter = Random.nextInt(1, chapterCount + 1)

        val db = dbHelper.readableDatabase
        val verses = mutableListOf<Verse>()
        val cursor = db.query(
            DatabaseHelper.TABLE_VERSES,
            null,
            "${DatabaseHelper.COLUMN_BOOK_ID} = ? AND ${DatabaseHelper.COLUMN_CHAPTER} = ?",
            arrayOf(randomBook.book_number.toString(), randomChapter.toString()),
            null,
            null,
            null
        )

        cursor.use { c ->
            val verseCount = c.count
            if (verseCount > 0) {
                val startIndex = Random.nextInt(verseCount)
                val rangeLength = Random.nextInt(1, range + 1).coerceAtMost(verseCount - startIndex)
                c.moveToPosition(startIndex)
                repeat(rangeLength) {
                    verses.add(c.toVerse())
                    if (!c.moveToNext()) {
                        return@repeat
                    }
                }
            }
        }
        verses
    }

    suspend fun getVerses(bookId: Int, chapter: Int): List<Verse> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val verses = mutableListOf<Verse>()
        val cursor = db.query(
            DatabaseHelper.TABLE_VERSES,
            null,
            "${DatabaseHelper.COLUMN_BOOK_ID} = ? AND ${DatabaseHelper.COLUMN_CHAPTER} = ?",
            arrayOf(bookId.toString(), chapter.toString()),
            null,
            null,
            null
        )

        cursor.use { c ->
            while (c.moveToNext()) {
                verses.add(c.toVerse())
            }
        }
        verses
    }

    suspend fun getVerse(bookId: Int, chapter: Int, verse: Int): Verse? =
        withContext(Dispatchers.IO) {
            val db = dbHelper.readableDatabase
            var result: Verse? = null
            val cursor = db.query(
                DatabaseHelper.TABLE_VERSES,
                null,
                "${DatabaseHelper.COLUMN_BOOK_ID} = ? AND ${DatabaseHelper.COLUMN_CHAPTER} = ? AND ${DatabaseHelper.COLUMN_VERSE} = ?",
                arrayOf(bookId.toString(), chapter.toString(), verse.toString()),
                null,
                null,
                null
            )

            cursor.use { c ->
                if (c.moveToFirst()) {
                    result = c.toVerse()
                }
            }
            result
        }

    suspend fun getBooks(): List<Book> = withContext(Dispatchers.IO) {
        if (bookCache.isNotEmpty()) {
            return@withContext bookCache.values.toList()
        }

        val db = dbHelper.readableDatabase
        val books = mutableListOf<Book>()
        val cursor = db.query(DatabaseHelper.TABLE_BOOKS, null, null, null, null, null, "_id ASC")

        cursor.use { c ->
            while (c.moveToNext()) {
                val book = c.toBook()
                books.add(book)
                bookCache[book.book_number] = book
            }
        }
        books
    }

    suspend fun getChapterCount(bookId: Int): Int = withContext(Dispatchers.IO) {
        if (chapterCountCache.containsKey(bookId)) {
            return@withContext chapterCountCache.getValue(bookId)
        }

        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT MAX(${DatabaseHelper.COLUMN_CHAPTER}) FROM ${DatabaseHelper.TABLE_VERSES} WHERE ${DatabaseHelper.COLUMN_BOOK_ID} = ?",
            arrayOf(bookId.toString())
        )
        var chapterCount = 0
        cursor.use { c ->
            if (c.moveToFirst()) {
                chapterCount = c.getInt(0)
            }
        }
        chapterCountCache[bookId] = chapterCount
        chapterCount
    }

    suspend fun preloadCurrentCommentary(version: String) = withContext(Dispatchers.IO) {
        val commentaryVersion = commentaryDBMap[getVersionKey(version)]
        if (commentaryVersion != null) {
            try {
                dbManager.getDatabase(commentaryVersion)
            } catch (e: IOException) {
                // Ignore
            }
        }

        if (version.contains("+")) {
            try {
                dbManager.getDatabase("secedictionary.sqlite3")
            } catch (e: IOException) {
                // Ignore
            }
        }
    }

    suspend fun loadCommentaryForVerse(
        verse: Verse,
        tagContent: String,
        displayVersion: String
    ): String = withContext(Dispatchers.IO) {
        if (displayVersion.contains("+") && tagContent.toIntOrNull() != null) {
            return@withContext loadDictionaryDefinition(verse, tagContent)
        }

        val versionKey = getVersionKey(displayVersion)
        val dbName = versionKey?.let { commentaryDBMap[it] }

        if (dbName == null) {
            return@withContext loadWordDefinition(tagContent)
        }

        val commentaryDbHelper = dbManager.getDatabase(dbName)
        val db = commentaryDbHelper.readableDatabase

        val cursor = db.query(
            "commentaries",
            arrayOf("text"),
            "book_number = ? AND chapter_number_from = ? AND verse_number_from = ? AND marker = ?",
            arrayOf(
                verse.book_number.toString(),
                verse.chapter.toString(),
                verse.verse.toString(),
                tagContent
            ),
            null,
            null,
            null
        )

        cursor.use { c ->
            if (c.moveToFirst()) {
                stripTags(c.getString(0))
            } else {
                loadWordDefinition(tagContent) // Fallback to word dictionary
            }
        }
    }

    private suspend fun loadDictionaryDefinition(verse: Verse, tagContent: String): String =
        withContext(Dispatchers.IO) {
            val dictionaryDbHelper = dbManager.getDatabase("secedictionary.sqlite3")
            val db = dictionaryDbHelper.readableDatabase
            val testament = getTestament(verse.book_number)
            val prefix = if (testament == Testament.NT) "G" else "H"
            val strongNumber = "$prefix$tagContent"

            val cursor = db.query(
                "dictionary",
                arrayOf("definition"),
                "topic = ?",
                arrayOf(strongNumber),
                null,
                null,
                null
            )

            cursor.use { c ->
                if (c.moveToFirst()) {
                    val definition = c.getString(0)
                    var cleanedDefinition = stripTags(definition)
                        .replace("‎", "")
                        .replace("&#x200e;", "")
                        .replace(Regex("\\s+"), ".\n\n")  // FIXED: Added escape for regex
                        .trim()
                    cleanedDefinition = cleanedDefinition.replace(
                        Regex(
                            "LN:\\s*\\d+(?:\\.\\d+)?(?:\\s*,\\s*\\d+(?:\\.\\d+)?)*\\s*;?\\s*(?=[A-Za-z]|$)",
                            RegexOption.IGNORE_CASE
                        ), ""
                    )
                    cleanedDefinition = cleanedDefinition.replace(
                        Regex("([a-zA-Z])(KJV)", RegexOption.IGNORE_CASE),
                        "$1 KJV"
                    )
                        .replace(
                            Regex("([a-zA-Z])(Derivation)", RegexOption.IGNORE_CASE),
                            "$1 Derivation"
                        )

                    "Strong's $strongNumber (${if (testament == Testament.NT) "Greek" else "Hebrew"}):\n\n$cleanedDefinition"
                } else {
                    "No definition found for Strong's $strongNumber"
                }
            }
        }

    suspend fun loadWordDefinition(word: String): String = withContext(Dispatchers.IO) {
        val dictionaryDbHelper = dbManager.getDatabase("atsbd.dictionary.sqlite3")
        val db = dictionaryDbHelper.readableDatabase

        val cursor = db.query(
            "dictionary",
            arrayOf("definition"),
            "LOWER(topic) = LOWER(?)",
            arrayOf(word),
            null,
            null,
            null
        )

        cursor.use { c ->
            if (c.moveToFirst()) {
                val definition = c.getString(0)
                var cleanedDefinition = stripTags(definition)
                    .replace("‎", "")
                    .replace("&#x200e;", "")
                    .trim()
                if (cleanedDefinition.lowercase().startsWith(word.lowercase())) {
                    cleanedDefinition = cleanedDefinition.substring(word.length).trim()
                }
                "${word.uppercase()} - $cleanedDefinition"
            } else {
                "No definition found for \"$word\""
            }
        }
    }

    private fun Cursor.toVerse(): Verse {
        return Verse(
            book_number = getInt(getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_ID)),
            chapter = getInt(getColumnIndexOrThrow(DatabaseHelper.COLUMN_CHAPTER)),
            verse = getInt(getColumnIndexOrThrow(DatabaseHelper.COLUMN_VERSE)),
            text = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEXT))
        )
    }

    private fun Cursor.toBook(): Book {
        return Book(
            book_number = getInt(getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
            short_name = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_NAME)),
            long_name = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_BOOK_NAME)),
            book_color = ""
        )
    }
}