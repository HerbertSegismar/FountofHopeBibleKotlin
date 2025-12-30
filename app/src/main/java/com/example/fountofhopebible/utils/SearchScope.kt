package com.example.fountofhopebible.utils

sealed class SearchScope {
    abstract val label: String
    abstract val description: String
    abstract val category: String

    object Whole : SearchScope() {
        override val label = "Whole Bible"
        override val description = "Search all books (Genesis - Revelation)"
        override val category = "All"
    }

    object OldTestament : SearchScope() {
        override val label = "Old Testament"
        override val description = "Genesis - Malachi"
        override val category = "Old Testament"
    }

    object NewTestament : SearchScope() {
        override val label = "New Testament"
        override val description = "Matthew - Revelation"
        override val category = "New Testament"
    }

    object Pentateuch : SearchScope() {
        override val label = "Pentateuch"
        override val description = "Genesis - Deuteronomy"
        override val category = "Old Testament"
    }

    object HistoricalBooks : SearchScope() {
        override val label = "Historical Books"
        override val description = "Joshua - Esther"
        override val category = "Old Testament"
    }

    object WisdomBooks : SearchScope() {
        override val label = "Wisdom Books"
        override val description = "Job - Song of Solomon"
        override val category = "Old Testament"
    }

    object MajorProphets : SearchScope() {
        override val label = "Major Prophets"
        override val description = "Isaiah - Daniel"
        override val category = "Old Testament"
    }

    object MinorProphets : SearchScope() {
        override val label = "Minor Prophets"
        override val description = "Hosea - Malachi"
        override val category = "Old Testament"
    }

    object Gospels : SearchScope() {
        override val label = "Gospels"
        override val description = "Matthew - John"
        override val category = "New Testament"
    }

    object PaulineEpistles : SearchScope() {
        override val label = "Pauline Epistles"
        override val description = "Romans - Philemon"
        override val category = "New Testament"
    }

    object GeneralEpistles : SearchScope() {
        override val label = "General Epistles"
        override val description = "Hebrews - Jude"
        override val category = "New Testament"
    }

    object PropheticBooks : SearchScope() {
        override val label = "Prophetic Books"
        override val description = "Revelation"
        override val category = "New Testament"
    }

    companion object {
        val All: List<SearchScope> = listOf(
            Whole,
            OldTestament,
            NewTestament,
            Pentateuch,
            HistoricalBooks,
            WisdomBooks,
            MajorProphets,
            MinorProphets,
            Gospels,
            PaulineEpistles,
            GeneralEpistles,
            PropheticBooks
        )

        val WHOLE: SearchScope = Whole
    }
}

val defaultSearchScopes = listOf(
    SearchScope.Whole,
    SearchScope.OldTestament,
    SearchScope.NewTestament
)

val SCOPE_RANGES: Map<SearchScope, IntRange?> = mapOf(
    SearchScope.Whole to null,
    SearchScope.OldTestament to 10..460,
    SearchScope.NewTestament to 470..730,
    SearchScope.Pentateuch to 10..50,
    SearchScope.HistoricalBooks to 60..130,
    SearchScope.WisdomBooks to 140..220,
    SearchScope.MajorProphets to 230..330,
    SearchScope.MinorProphets to 340..460,
    SearchScope.Gospels to 470..500,
    SearchScope.PaulineEpistles to 510..560,
    SearchScope.GeneralEpistles to 570..650,
    SearchScope.PropheticBooks to 660..730
)