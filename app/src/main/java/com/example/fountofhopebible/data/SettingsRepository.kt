package com.example.fountofhopebible.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.fountofhopebible.ui.theme.AppTheme
import com.example.fountofhopebible.ui.theme.ColorScheme
import com.example.fountofhopebible.utils.AppFontFamily
import com.example.fountofhopebible.utils.Storage
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ChapterMeasurement(
    val y: Int,
    val height: Int,
    val timestamp: Long,
    val fontSize: Int
)

typealias VersionMeasurements = Map<String, Map<String, ChapterMeasurement>>

class SettingsRepository(private val context: Context) {

    private val _theme = MutableStateFlow(AppTheme.LIGHT)
    val theme: StateFlow<AppTheme> = _theme.asStateFlow()

    private val _colorScheme = MutableStateFlow(ColorScheme.PURPLE)
    val colorScheme: StateFlow<ColorScheme> = _colorScheme.asStateFlow()

    private val _customColor = MutableStateFlow(Color.Black)
    val customColor: StateFlow<Color> = _customColor.asStateFlow()

    private val _fontFamily = MutableStateFlow(AppFontFamily.SYSTEM)
    val fontFamily: StateFlow<AppFontFamily> = _fontFamily.asStateFlow()

    private val _fontSize = MutableStateFlow(16)
    val fontSize: StateFlow<Int> = _fontSize.asStateFlow()

    private val _measurements = MutableStateFlow<VersionMeasurements>(emptyMap())
    val measurements: StateFlow<VersionMeasurements> = _measurements.asStateFlow()

    companion object {
        private const val THEME_KEY = "theme"
        private const val COLOR_SCHEME_KEY = "color_scheme"
        private const val CUSTOM_COLOR_KEY = "custom_color"
        private const val FONT_FAMILY_KEY = "font_family"
        private const val FONT_SIZE_KEY = "font_size"
        private const val MEASUREMENTS_KEY = "chapter_measurements"
        private const val MEASUREMENT_EXPIRY = 7 * 24 * 60 * 60 * 1000 // 7 days
    }

    suspend fun loadSettings() {
        val themeTypeToken = object : TypeToken<AppTheme>() {}
        _theme.value = Storage.getItem(context, THEME_KEY, themeTypeToken) ?: AppTheme.LIGHT

        val colorSchemeTypeToken = object : TypeToken<ColorScheme>() {}
        _colorScheme.value = Storage.getItem(context, COLOR_SCHEME_KEY, colorSchemeTypeToken) ?: ColorScheme.PURPLE

        // Load custom color
        val intTypeToken = object : TypeToken<Int>() {}
        val storedColor = Storage.getItem<Int>(context, CUSTOM_COLOR_KEY, intTypeToken)
        _customColor.value = if (storedColor != null) Color(storedColor) else Color.Black

        val fontFamilyTypeToken = object : TypeToken<AppFontFamily>() {}
        _fontFamily.value = Storage.getItem(context, FONT_FAMILY_KEY, fontFamilyTypeToken) ?: AppFontFamily.SYSTEM

        val fontSizeTypeToken = object : TypeToken<Int>() {}
        _fontSize.value = Storage.getItem(context, FONT_SIZE_KEY, fontSizeTypeToken) ?: 16

        val measurementsTypeToken = object : TypeToken<VersionMeasurements>() {}
        _measurements.value = Storage.getItem(context, MEASUREMENTS_KEY, measurementsTypeToken) ?: emptyMap()
    }

    suspend fun setTheme(theme: AppTheme) {
        Storage.setItem(context, THEME_KEY, theme)
        _theme.value = theme
    }

    suspend fun setColorScheme(colorScheme: ColorScheme) {
        Storage.setItem(context, COLOR_SCHEME_KEY, colorScheme)
        _colorScheme.value = colorScheme
    }

    suspend fun setCustomColor(color: Color) {
        Storage.setItem(context, CUSTOM_COLOR_KEY, color.toArgb())
        _customColor.value = color
    }

    suspend fun setFontFamily(fontFamily: AppFontFamily) {
        Storage.setItem(context, FONT_FAMILY_KEY, fontFamily)
        _fontFamily.value = fontFamily
    }

    suspend fun setFontSize(size: Int) {
        val newSize = size.coerceIn(8, 50)
        Storage.setItem(context, FONT_SIZE_KEY, newSize)
        _fontSize.value = newSize
    }

    suspend fun storeChapterMeasurement(version: String, bookId: Int, chapter: Int, measurement: ChapterMeasurement) {
        val newMeasurements = _measurements.value.toMutableMap()
        val versionMeasurements = newMeasurements[version]?.toMutableMap() ?: mutableMapOf()
        versionMeasurements["$bookId-$chapter"] = measurement
        newMeasurements[version] = versionMeasurements
        Storage.setItem(context, MEASUREMENTS_KEY, newMeasurements)
        _measurements.value = newMeasurements
    }

    fun getChapterMeasurement(version: String, bookId: Int, chapter: Int, currentFontSize: Int?): ChapterMeasurement? {
        val measurement = _measurements.value[version]?.get("$bookId-$chapter")
        if (measurement != null) {
            if (System.currentTimeMillis() - measurement.timestamp > MEASUREMENT_EXPIRY) {
                return null
            }
            if (currentFontSize != null && kotlin.math.abs(measurement.fontSize - currentFontSize) > 2) {
                return null
            }
            return measurement
        }
        return null
    }

    suspend fun clearAllMeasurements() {
        Storage.removeItem(context, MEASUREMENTS_KEY)
        _measurements.value = emptyMap()
    }
}