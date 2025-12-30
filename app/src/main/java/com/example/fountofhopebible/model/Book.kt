package com.example.fountofhopebible.model

import com.example.fountofhopebible.utils.Testament

data class Book(
    val book_number: Int,
    val short_name: String,
    val long_name: String,
    val book_color: String,
    val is_present: Boolean? = null,
    val testament: Testament? = null,
    val chapters: Int? = null
)
