package com.example.fountofhopebible.ui.hooks

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.fountofhopebible.model.Verse

/**
 * A composable hook that manages the scrolling logic for a chapter.
 *
 * This is the Jetpack Compose equivalent of the scrolling and measurement
 * part of the `useChapterLoader` React hook. It takes the loaded verses
 * and a target verse, and provides a `LazyListState` that automatically
 * scrolls to the target verse when the data is ready.
 *
 * @param verses The list of verses for the chapter.
 * @param targetVerse The verse number to scroll to.
 * @return The `LazyListState` to be used with a `LazyColumn`.
 */
@Composable
fun useChapterLoader(verses: List<Verse>, targetVerse: Int?): LazyListState {
    val listState = rememberLazyListState()

    // LaunchedEffect will run the scrolling logic when the verses or targetVerse change.
    // It's the Compose equivalent of useEffect for running side effects like scrolling.
    LaunchedEffect(verses, targetVerse) {
        if (verses.isNotEmpty() && targetVerse != null && targetVerse != -1) {
            val index = verses.indexOfFirst { it.verse == targetVerse }
            if (index != -1) {
                // Animate the scroll to the target verse.
                listState.animateScrollToItem(index)
            }
        }
    }

    return listState
}
