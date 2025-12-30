package com.example.fountofhopebible.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.FileOutputStream
import java.io.IOException

class DatabaseHelper(private val context: Context, private val dbName: String) : SQLiteOpenHelper(context, dbName, null, 1) {

    companion object {
        // Table for verses
        const val TABLE_VERSES = "verses"
        const val COLUMN_ID = "_id"
        const val COLUMN_BOOK_ID = "book_id"
        const val COLUMN_CHAPTER = "chapter"
        const val COLUMN_VERSE = "verse"
        const val COLUMN_TEXT = "text"

        // Table for books
        const val TABLE_BOOKS = "books"
        const val COLUMN_BOOK_NAME = "name"
    }

    init {
        createDatabase()
    }

    private fun createDatabase() {
        if (!checkDatabase()) {
            this.readableDatabase
            close()
            try {
                copyDatabase()
            } catch (e: IOException) {
                throw Error("Error copying database", e)
            }
        }
    }

    private fun checkDatabase(): Boolean {
        val dbFile = context.getDatabasePath(dbName)
        return dbFile.exists()
    }

    @Throws(IOException::class)
    private fun copyDatabase() {
        context.assets.open(dbName).use { inputStream ->
            val outFile = context.getDatabasePath(dbName)
            FileOutputStream(outFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // No need to create tables as we are copying a pre-populated database
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Handle database upgrades here if needed in the future
    }
}
