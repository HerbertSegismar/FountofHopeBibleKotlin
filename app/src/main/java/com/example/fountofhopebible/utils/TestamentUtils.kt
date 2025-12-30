package com.example.fountofhopebible.utils

data class BookInfo(val short: String, val long: String, val standardNumber: Int)

enum class Testament {
    OT, NT
}

val BIBLE_BOOKS_MAP: Map<Int, BookInfo> = mapOf(
    10 to BookInfo("Gen", "Genesis", 1),
    20 to BookInfo("Exo", "Exodus", 2),
    30 to BookInfo("Lev", "Leviticus", 3),
    40 to BookInfo("Num", "Numbers", 4),
    50 to BookInfo("Deu", "Deuteronomy", 5),
    60 to BookInfo("Jos", "Joshua", 6),
    70 to BookInfo("Jdg", "Judges", 7),
    80 to BookInfo("Rut", "Ruth", 8),
    90 to BookInfo("1Sa", "1 Samuel", 9),
    100 to BookInfo("2Sa", "2 Samuel", 10),
    110 to BookInfo("1Ki", "1 Kings", 11),
    120 to BookInfo("2Ki", "2 Kings", 12),
    130 to BookInfo("1Ch", "1 Chronicles", 13),
    140 to BookInfo("2Ch", "2 Chronicles", 14),
    150 to BookInfo("Ezr", "Ezra", 15),
    160 to BookInfo("Neh", "Nehemiah", 16),
    190 to BookInfo("Est", "Esther", 17),
    220 to BookInfo("Job", "Job", 18),
    230 to BookInfo("Psa", "Psalms", 19),
    240 to BookInfo("Pro", "Proverbs", 20),
    250 to BookInfo("Ecc", "Ecclesiastes", 21),
    260 to BookInfo("Son", "Songs", 22),
    290 to BookInfo("Isa", "Isaiah", 23),
    300 to BookInfo("Jer", "Jeremiah", 24),
    310 to BookInfo("Lam", "Lamentations", 25),
    330 to BookInfo("Eze", "Ezekiel", 26),
    340 to BookInfo("Dan", "Daniel", 27),
    350 to BookInfo("Hos", "Hosea", 28),
    360 to BookInfo("Joe", "Joel", 29),
    370 to BookInfo("Amo", "Amos", 30),
    380 to BookInfo("Oba", "Obadiah", 31),
    390 to BookInfo("Jon", "Jonah", 32),
    400 to BookInfo("Mic", "Micah", 33),
    410 to BookInfo("Nah", "Nahum", 34),
    420 to BookInfo("Hab", "Habakkuk", 35),
    430 to BookInfo("Zep", "Zephaniah", 36),
    440 to BookInfo("Hag", "Haggai", 37),
    450 to BookInfo("Zec", "Zechariah", 38),
    460 to BookInfo("Mal", "Malachi", 39),
    470 to BookInfo("Mat", "Matthew", 40),
    480 to BookInfo("Mar", "Mark", 41),
    490 to BookInfo("Luk", "Luke", 42),
    500 to BookInfo("Joh", "John", 43),
    510 to BookInfo("Act", "Acts", 44),
    520 to BookInfo("Rom", "Romans", 45),
    530 to BookInfo("1Co", "1 Corinthians", 46),
    540 to BookInfo("2Co", "2 Corinthians", 47),
    550 to BookInfo("Gal", "Galatians", 48),
    560 to BookInfo("Eph", "Ephesians", 49),
    570 to BookInfo("Phi", "Philippians", 50),
    580 to BookInfo("Col", "Colossians", 51),
    590 to BookInfo("1Th", "1 Thessalonians", 52),
    600 to BookInfo("2Th", "2 Thessalonians", 53),
    610 to BookInfo("1Ti", "1 Timothy", 54),
    620 to BookInfo("2Ti", "2 Timothy", 55),
    630 to BookInfo("Tit", "Titus", 56),
    640 to BookInfo("Phlm", "Philemon", 57),
    650 to BookInfo("Heb", "Hebrews", 58),
    660 to BookInfo("Jam", "James", 59),
    670 to BookInfo("1Pe", "1 Peter", 60),
    680 to BookInfo("2Pe", "2 Peter", 61),
    690 to BookInfo("1Jo", "1 John", 62),
    700 to BookInfo("2Jo", "2 John", 63),
    710 to BookInfo("3Jo", "3 John", 64),
    720 to BookInfo("Jud", "Jude", 65),
    730 to BookInfo("Rev", "Revelation", 66),
)

fun getTestament(bookNumber: Int): Testament {
    return if (bookNumber <= 460) Testament.OT else Testament.NT
}

data class StandardBookNumber(val number: Int)

fun getBookByNumber(bookNumber: Int): StandardBookNumber {
    val standardNumber = bookNumber / 10
    return StandardBookNumber(standardNumber)
}

fun getBookInfo(bookNumber: Int): BookInfo? {
    return BIBLE_BOOKS_MAP[bookNumber]
}

data class VerseRange(val start: Int, val end: Int)

fun parseVerseList(verseStr: String): List<VerseRange> {
    if (verseStr.isBlank()) return emptyList()

    val ranges = mutableListOf<VerseRange>()
    val rangeRegex = "(\\d+)(?:\\s*(?:[-–—]|\\s*to\\s*)\\s*(\\d+))?".toRegex(RegexOption.IGNORE_CASE)

    val parts = verseStr.split(",").map { it.trim() }

    parts.forEach { part ->
        rangeRegex.find(part)?.let { match ->
            val start = match.groupValues[1].toInt()
            val end = match.groupValues[2].takeIf { it.isNotEmpty() }?.toInt() ?: start
            ranges.add(VerseRange(start, end))
        }
    }
    return ranges
}
