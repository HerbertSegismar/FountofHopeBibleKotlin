package com.example.fountofhopebible.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.fountofhopebible.ui.viewmodels.SettingsViewModel

enum class AppTheme {
    LIGHT,
    DARK
}

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun FountOfHopeBibleTheme(
    settingsViewModel: SettingsViewModel,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorSchemeState by settingsViewModel.colorScheme.collectAsState(
        initial = ColorScheme.PURPLE
    )
    val customColorState by settingsViewModel.customColor.collectAsState(
        initial = Color.Black // or your default color
    )


    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> when (colorSchemeState) {
            ColorScheme.PURPLE -> DarkColorScheme
            ColorScheme.GREEN -> darkColorScheme(primary = Color(0xFF059669))
            ColorScheme.RED -> darkColorScheme(primary = Color(0xFFDC2626))
            ColorScheme.YELLOW -> darkColorScheme(primary = Color(0xFFD97706))
            ColorScheme.CUSTOM -> darkColorScheme(primary = customColorState)
        }
        else -> when (colorSchemeState) {
            ColorScheme.PURPLE -> LightColorScheme
            ColorScheme.GREEN -> lightColorScheme(primary = Color(0xFF10B981))
            ColorScheme.RED -> lightColorScheme(primary = Color(0xFFEF4444))
            ColorScheme.YELLOW -> lightColorScheme(primary = Color(0xFFF59E0B))
            ColorScheme.CUSTOM -> lightColorScheme(primary = customColorState)
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun getThemeColors(
    theme: AppTheme,
    colorScheme: ColorScheme,
    customColor: Color
): ThemeColors {
    val darkTheme = when (theme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
    }
    return when {
        darkTheme -> ThemeColors(
            wordsOfJesus = Color.Red,
            tagColor = Color.Blue,
            searchHighlightBg = Color.Yellow,
            highlightBg = Color.Yellow.copy(alpha = 0.3f),
            highlightIcon = Color.Yellow,
            verseNumber = Color.Gray,
            highlightText = Color.Black,
            textPrimary = Color.White
        )
        else -> ThemeColors(
            wordsOfJesus = Color.Red,
            tagColor = Color.Blue,
            searchHighlightBg = Color.Yellow,
            highlightBg = Color.Yellow.copy(alpha = 0.3f),
            highlightIcon = Color.Yellow,
            verseNumber = Color.Gray,
            highlightText = Color.Black,
            textPrimary = Color.Black
        )
    }
}
