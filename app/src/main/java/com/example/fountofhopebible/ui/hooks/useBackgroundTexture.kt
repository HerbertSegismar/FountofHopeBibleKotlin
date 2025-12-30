package com.example.fountofhopebible.ui.hooks

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.fountofhopebible.utils.Storage
import com.example.fountofhopebible.utils.bgTextures
import com.google.gson.reflect.TypeToken

/**
 * State holder for the background texture.
 *
 * @param source The asset path or URI for the background image.
 * @param overlayColor The calculated color of the overlay to be drawn on top of the image.
 * @param hasSource Whether a valid image source is available.
 */
data class BackgroundTextureState(
    val source: String?,
    val overlayColor: Color,
    val hasSource: Boolean
)

/**
 * A Composable hook that manages the state for the background texture.
 *
 * It loads settings from storage and determines the correct image source and overlay color.
 * This is the Jetpack Compose equivalent of the useBackgroundTexture React hook.
 *
 * @param overrideIndex Optional index to override the stored setting.
 * @param overrideOpacity Optional opacity to override the stored setting.
 * @param overrideCustomTextureUri Optional URI to override the stored custom texture.
 * @return A [BackgroundTextureState] object.
 */
@Composable
fun useBackgroundTexture(
    overrideIndex: Int? = null,
    overrideOpacity: Float? = null,
    overrideCustomTextureUri: String? = null
): BackgroundTextureState {
    val context = LocalContext.current
    val isDarkTheme = isSystemInDarkTheme()

    // Create TypeToken objects for each type
    val intTypeToken = object : TypeToken<Int>() {}
    val floatTypeToken = object : TypeToken<Float>() {}
    val stringTypeToken = object : TypeToken<String>() {}

    // Load settings from DataStore, recomposing when they change.
    // This is analogous to useEffect/useState with AsyncStorage.
    val index by produceState(initialValue = 0, overrideIndex) {
        if (overrideIndex == null) {
            value = Storage.getItem(context, "bgImageIndex", intTypeToken) ?: 0
        }
    }

    val opacity by produceState(initialValue = 0.5f, overrideOpacity) {
        if (overrideOpacity == null) {
            value = Storage.getItem(context, "bgTextureOpacity", floatTypeToken) ?: 0.5f
        }
    }

    val customTextureUri by produceState<String?>(initialValue = null, overrideCustomTextureUri) {
        if (overrideCustomTextureUri == null) {
            value = Storage.getItem(context, "customTextureUri", stringTypeToken)
        }
    }

    // Determine effective values, using overrides if they exist.
    val effectiveIndex = overrideIndex ?: index
    val effectiveOpacity = overrideOpacity ?: opacity
    val effectiveCustomTextureUri = overrideCustomTextureUri ?: customTextureUri

    // useMemo is equivalent to `remember` in Compose. It re-runs the calculation
    // only when its keys (effectiveIndex, etc.) change.
    val sourcePath: String? = remember(effectiveIndex, effectiveCustomTextureUri) {
        when (effectiveIndex) {
            0 -> null
            34 -> effectiveCustomTextureUri
            else -> bgTextures[effectiveIndex]
        }
    }

    val hasSource = sourcePath != null

    val overlayColor = remember(isDarkTheme, hasSource, effectiveOpacity) {
        if (isDarkTheme) {
            Color(24, 19, 56, alpha = ((if (hasSource) 1 - effectiveOpacity else 1f) * 255).toInt())
        } else {
            Color(222, 216, 182, alpha = ((if (hasSource) 1 - effectiveOpacity else 1f) * 255).toInt())
        }
    }

    return BackgroundTextureState(
        source = sourcePath,
        overlayColor = overlayColor,
        hasSource = hasSource
    )
}