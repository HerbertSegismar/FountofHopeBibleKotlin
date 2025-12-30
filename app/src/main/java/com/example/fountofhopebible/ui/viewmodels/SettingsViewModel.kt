package com.example.fountofhopebible.ui.viewmodels

import androidx.compose.ui.graphics.Color // Add this import
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.data.SettingsRepository
import com.example.fountofhopebible.model.Book
import com.example.fountofhopebible.ui.theme.AppTheme
import com.example.fountofhopebible.ui.theme.ColorScheme
import com.example.fountofhopebible.utils.AppFontFamily
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val bibleRepository: BibleRepository
) : ViewModel() {

    private val _showColorPicker = MutableStateFlow(false)
    val showColorPicker = _showColorPicker.asStateFlow()

    val theme = settingsRepository.theme.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        AppTheme.LIGHT
    )

    val colorScheme = settingsRepository.colorScheme.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        ColorScheme.PURPLE
    )

    val fontFamily = settingsRepository.fontFamily.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        AppFontFamily.SYSTEM
    )

    val fontSize = settingsRepository.fontSize.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        16
    )

    val availableBibleVersions: StateFlow<List<Book>> = flow {
        emit(bibleRepository.getBooks())
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val customColor = settingsRepository.customColor.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        Color.Black // Now properly resolved
    )

    init {
        viewModelScope.launch {
            settingsRepository.loadSettings()
        }
    }

    fun setCustomColor(color: Color) {
        viewModelScope.launch {
            settingsRepository.setCustomColor(color)
        }
    }

    fun showColorPicker() {
        _showColorPicker.value = true
    }

    fun dismissColorPicker() {
        _showColorPicker.value = false
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
        }
    }

    fun setColorScheme(colorScheme: ColorScheme) {
        viewModelScope.launch {
            settingsRepository.setColorScheme(colorScheme)
        }
    }

    fun setFontFamily(fontFamily: AppFontFamily) {
        viewModelScope.launch {
            settingsRepository.setFontFamily(fontFamily)
        }
    }

    fun setFontSize(size: Int) {
        viewModelScope.launch {
            settingsRepository.setFontSize(size)
        }
    }
}
