package com.example.fountofhopebible.utils

import androidx.compose.ui.text.font.FontFamily

enum class AppFontFamily {
    SERIF,
    SANS_SERIF,
    SYSTEM
}

object Fonts {
    const val OswaldVariable = "Oswald-Variable"
    const val RubikGlitchRegular = "RubikGlitch-Regular"
    const val PoppinsRegular = "Poppins-Regular"
}

fun getAppFontFamily(fontFamily: AppFontFamily): FontFamily {
    return when (fontFamily) {
        AppFontFamily.SERIF -> FontFamily.Serif
        AppFontFamily.SANS_SERIF -> FontFamily.SansSerif
        AppFontFamily.SYSTEM -> FontFamily.Default
    }
}
