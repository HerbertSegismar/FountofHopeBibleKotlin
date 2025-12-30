package com.example.fountofhopebible.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MainUiState(
    val currentVersion: String = "kj2.sqlite3",
    val isInitializing: Boolean = false,
    val initializationError: String? = null
)

class MainViewModel(private val bibleRepository: BibleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun switchVersion(newVersion: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isInitializing = true)
            try {
                bibleRepository.switchVersion(newVersion)
                _uiState.value = _uiState.value.copy(currentVersion = newVersion, isInitializing = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isInitializing = false, initializationError = "Failed to switch version")
            }
        }
    }
}
