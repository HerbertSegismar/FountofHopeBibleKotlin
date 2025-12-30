package com.example.fountofhopebible.utils

fun stripTags(text: String): String {
    var cleaned = text.replace(Regex("<script\\b[^<]*(?:(?!<\\/script>)<[^<]*)*<\\/script\\s*>", RegexOption.IGNORE_CASE), "")

    cleaned = Regex("<[^>]*>").replace(cleaned) { matchResult ->
        val pos = matchResult.range.last + 1
        if (pos < text.length) {
            val textAfter = text.substring(pos)
            when {
                Regex("^\\d+[a-zA-Z]").containsMatchIn(textAfter) -> ""
                Regex("^\\d+\\.").containsMatchIn(textAfter) -> "\n\n"
                textAfter.firstOrNull()?.isDigit() == true -> " "
                else -> ""
            }
        } else {
            ""
        }
    }

    cleaned = cleaned.replace(Regex("&(?:larr|rarr|uarr|darr|harr|laquo|raquo|lt|gt);", RegexOption.IGNORE_CASE), "")
    cleaned = cleaned.replace(Regex(" +"), " ").replace(Regex("\n+"), "\n\n").trim()

    return cleaned
}
