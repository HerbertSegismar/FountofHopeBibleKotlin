@file:Suppress("UNCHECKED_CAST")

package com.example.fountofhopebible.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.fountofhopebible.data.BibleRepository
import com.example.fountofhopebible.data.BookmarksRepository
import com.example.fountofhopebible.data.HighlightsRepository
import com.example.fountofhopebible.data.SettingsRepository

class ViewModelFactory(
    private val bibleRepository: BibleRepository,
    private val bookmarksRepository: BookmarksRepository,
    private val settingsRepository: SettingsRepository,
    private val highlightsRepository: HighlightsRepository,
    context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val savedStateHandle = extras.createSavedStateHandle()

        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(bibleRepository) as T
            }
            modelClass.isAssignableFrom(BookmarksViewModel::class.java) -> {
                BookmarksViewModel(bibleRepository, bookmarksRepository) as T
            }
            modelClass.isAssignableFrom(SearchViewModel::class.java) -> {
                SearchViewModel(bibleRepository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(settingsRepository, bibleRepository) as T
            }
            modelClass.isAssignableFrom(ReaderViewModel::class.java) -> {
                ReaderViewModel(
                    bibleRepository = bibleRepository,
                    highlightsRepository = highlightsRepository,
                    bookmarksRepository = bookmarksRepository,
                    savedStateHandle = savedStateHandle
                ) as T
            }
            modelClass.isAssignableFrom(NavigationViewModel::class.java) -> {
                NavigationViewModel(bibleRepository) as T
            }
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(bibleRepository) as T
            }
            modelClass.isAssignableFrom(EnhancedModalViewModel::class.java) -> {
                EnhancedModalViewModel(bibleRepository, savedStateHandle) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${'$'}{modelClass.name}")
        }
    }
}
