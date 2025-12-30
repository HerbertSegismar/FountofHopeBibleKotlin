package com.example.fountofhopebible.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Font families are defined here.
// NOTE: The original file was referencing font resources that are not in the project.
// This would cause a crash. I've replaced them with system default fonts as placeholders.
// To use your custom fonts, please add the font files to the `app/src/main/res/font` directory
// and uncomment the original code.

//val Oswald = FontFamily(
//    Font(R.font.oswald_variable, FontWeight.Normal)
//)
val Oswald = FontFamily.Default

//val RubikGlitch = FontFamily(
//    Font(R.font.rubikGlitch_regular, FontWeight.Normal)
//)
val RubikGlitch = FontFamily.Monospace

//val Poppins = FontFamily(
//    Font(R.font.poppins_regular, FontWeight.Normal)
//)
val Poppins = FontFamily.SansSerif

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Oswald,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
