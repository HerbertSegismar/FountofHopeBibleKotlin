package com.example.fountofhopebible.utils

import kotlin.math.max
import kotlin.math.min

fun levenshteinDistance(str1: String, str2: String): Int {
    val matrix = Array(str2.length + 1) { IntArray(str1.length + 1) }

    for (i in 0..str2.length) {
        matrix[i][0] = i
    }
    for (j in 0..str1.length) {
        matrix[0][j] = j
    }

    for (i in 1..str2.length) {
        for (j in 1..str1.length) {
            matrix[i][j] = if (str2[i - 1] == str1[j - 1]) {
                matrix[i - 1][j - 1]
            } else {
                1 + min(min(matrix[i - 1][j], matrix[i][j - 1]), matrix[i - 1][j - 1])
            }
        }
    }

    return matrix[str2.length][str1.length]
}

fun getSimilarity(str1: String, str2: String): Double {
    val distance = levenshteinDistance(str1.lowercase(), str2.lowercase())
    val maxLength = max(str1.length, str2.length)
    return if (maxLength == 0) 1.0 else 1.0 - distance.toDouble() / maxLength
}

fun findBestMatch(query: String, candidates: List<String>, minSimilarity: Double = 0.8): String? {
    var bestMatch: String? = null
    var bestSimilarity = 0.0

    for (candidate in candidates) {
        val similarity = getSimilarity(query, candidate)
        if (similarity > bestSimilarity && similarity >= minSimilarity) {
            bestSimilarity = similarity
            bestMatch = candidate
        }
    }

    return bestMatch
}
