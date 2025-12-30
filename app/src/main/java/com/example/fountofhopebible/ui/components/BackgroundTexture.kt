package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter

/**
 * A composable that displays a background image with a color overlay.
 *
 * This is the Jetpack Compose equivalent of the BackgroundTexture React Native component.
 *
 * @param modifier The modifier to be applied to the layout.
 * @param source The resource ID or URI for the background image.
 * @param overlayColor The color of the overlay to be drawn on top of the image.
 * @param content The content to be displayed on top of the background and overlay.
 */
@Composable
fun BackgroundTexture(
    modifier: Modifier = Modifier,
    source: Any?,
    overlayColor: Color,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        if (source != null) {
            Image(
                painter = rememberAsyncImagePainter(source),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(overlayColor)
            ) {
                content()
            }
        } else {
            // If no source, just draw the content with the overlay color as background
            Box(modifier = Modifier.fillMaxSize().background(overlayColor)) {
                content()
            }
        }
    }
}
