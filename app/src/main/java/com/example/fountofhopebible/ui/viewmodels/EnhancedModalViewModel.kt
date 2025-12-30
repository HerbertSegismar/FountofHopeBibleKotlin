package com.example.fountofhopebible.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.model.Verse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ModalState {
    data class Commentary(val tagContent: String, val verse: Verse) : ModalState()
    data class Word(val word: String) : ModalState()
}

data class EnhancedModalUiState(
    val modalState: ModalState? = null,
    val commentaryText: String = "",
    val wordDefinition: String = "",
    val isLoading: Boolean = false
)

class EnhancedModalViewModel(
    private val bibleRepository: BibleRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(EnhancedModalUiState())
    val uiState: StateFlow<EnhancedModalUiState> = _uiState.asStateFlow()

    fun openCommentary(tagContent: String, verse: Verse) {
        _uiState.value = EnhancedModalUiState(modalState = ModalState.Commentary(tagContent, verse), isLoading = true)
        viewModelScope.launch {
            val commentary = bibleRepository.loadCommentaryForVerse(verse, tagContent, "KJV+") // Simplified
            _uiState.value = _uiState.value.copy(commentaryText = commentary, isLoading = false)
        }
    }

    fun openWord(word: String) {
        _uiState.value = EnhancedModalUiState(modalState = ModalState.Word(word), isLoading = true)
        viewModelScope.launch {
            val definition = bibleRepository.loadWordDefinition(word)
            _uiState.value = _uiState.value.copy(wordDefinition = definition, isLoading = false)
        }
    }

    fun closeModal() {
        _uiState.value = EnhancedModalUiState()
    }
}
