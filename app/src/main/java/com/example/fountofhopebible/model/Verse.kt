package com.example.fountofhopebible.model

import com.example.fountofhopebible.utils.Testament

data class Verse(
    val book_number: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val book_name: String? = null,
    val book_color: String? = null,
    val testament: Testament? = null,
    val yPos: Float = 0f
)
