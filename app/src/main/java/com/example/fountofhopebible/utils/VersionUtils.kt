package com.example.fountofhopebible.utils

import kotlin.text.uppercase

val commentaryDBMap = mapOf(
    "AMPC" to "ampccom.sqlite3",
    "ESVGSB" to "esvgsbcom.sqlite3",
    "NKJV" to "nkjvcom.sqlite3",
    "CSB17" to "csb17com.sqlite3",
    "ESV" to "esvcom.sqlite3",
    "NIV11" to "niv11com.sqlite3",
    "NLT15" to "nlt15com.sqlite3",
    "RV1895" to "rv1895com.sqlite3",
)

val displayToStemMap = mapOf(
    "AMPC" to "ampc",
    "NIV11" to "niv11",
    "CSB17" to "csb17",
    "YLT" to "ylt",
    "NLT15" to "nlt15",
    "NKJV" to "nkjv",
    "NASB" to "nasb+",
    "Logos" to "logos",
    "KJ2" to "kj2",
    "KJV" to "kjv+",
    "ESV" to "esv",
    "ESVGSB" to "esvgsb",
    "IESV" to "iesvth",
    "RV1895" to "rv1895",
    "CEBB" to "cebB",
    "MBB05" to "mbb05",
    "TAGAB01" to "tagab01",
    "TAGMB12" to "tagmb12",
    "HILAB82" to "hilab82",
)

val versionDisplayNames = mapOf(
    "ampc.sqlite3" to "AMPC",
    "cebB.sqlite3" to "CEBB",
    "csb17.sqlite3" to "CSB17",
    "esv.sqlite3" to "ESV",
    "esvgsb.sqlite3" to "ESVGSB",
    "hilab82.sqlite3" to "HILAB82",
    "iesvth.sqlite3" to "IESV",
    "kj2.sqlite3" to "KJ2",
    "kjv+.sqlite3" to "KJV+",
    "logos.sqlite3" to "Logos",
    "mbb05.sqlite3" to "MBB05",
    "nasb+.sqlite3" to "NASB+",
    "niv11.sqlite3" to "NIV11",
    "nkjv.sqlite3" to "NKJV",
    "nlt15.sqlite3" to "NLT15",
    "rv1895.sqlite3" to "RV1895",
    "tagab01.sqlite3" to "TAGAB01",
    "tagmb12.sqlite3" to "TAGMB12",
    "ylt.sqlite3" to "YLT",
)

val versionDescriptions = mapOf(
    "ampc.sqlite3" to "Amplified Bible Classic Edition",
    "cebB.sqlite3" to "Cebuano Bible",
    "csb17.sqlite3" to "Christian Standard Bible",
    "esv.sqlite3" to "English Standard Version",
    "esvgsb.sqlite3" to "ESV Global Study Bible",
    "hilab82.sqlite3" to "Hiligaynon Ang Biblia 1982",
    "iesvth.sqlite3" to "The Interlinear English-Greek NT",
    "kj2.sqlite3" to "King James 2000",
    "kjv+.sqlite3" to "King James Version 1769",
    "logos.sqlite3" to "Logos Bible",
    "mbb05.sqlite3" to "Magandang Balita Biblia 2005",
    "nasb+.sqlite3" to "New American Standard Bible",
    "niv11.sqlite3" to "New International Version",
    "nkjv.sqlite3" to "New King James Version",
    "nlt15.sqlite3" to "New Living Translation",
    "rv1895.sqlite3" to "Revised Version with Apocrypha",
    "tagab01.sqlite3" to "Tagalog Biblia 2001",
    "tagmb12.sqlite3" to "Tagalog Magandang Balita 2012",
    "ylt.sqlite3" to "Young's Literal Translation",
)

fun getVersionDisplayName(version: String): String {
    return versionDisplayNames[version] ?: version
}

fun getVersionDescription(version: String): String {
    return versionDescriptions[version] ?: "Bible translation"
}

fun getVersionKey(displayVersion: String?): String? {
    if (displayVersion == null) return null

    displayToStemMap[displayVersion]?.let {
        return it.uppercase()
    }

    val normalized = displayVersion.uppercase().replace(Regex("\\s*\\(\\d{4}\\)"), "").trim()

    val normalizedToStem = mapOf(
        "CSB" to "csb17",
        "NLT" to "nlt15",
        "NIV" to "niv11",
        "RV" to "rv1895",
    )

    val normKey = normalized.replace(Regex("\\s+"), "")
    normalizedToStem[normKey]?.let {
        return it.uppercase()
    }

    return null
}

fun getDatabaseFilename(displayVersion: String?): String? {
    val stem = getVersionKey(displayVersion)?.lowercase() ?: return null
    return "$stem.sqlite3"
}

