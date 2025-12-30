package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ButtonVariant {
    Primary,
    Secondary,
    Outline
}

enum class ButtonSize {
    Small,
    Medium,
    Large
}

@Composable
fun AppButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    loading: Boolean = false,
    enabled: Boolean = true,
    size: ButtonSize = ButtonSize.Medium
) {
    val sizeStyles = when (size) {
        ButtonSize.Small -> Triple(PaddingValues(horizontal = 16.dp, vertical = 8.dp), 14.sp, 16.dp)
        ButtonSize.Medium -> Triple(PaddingValues(horizontal = 20.dp, vertical = 12.dp), 16.sp, 20.dp)
        ButtonSize.Large -> Triple(PaddingValues(horizontal = 24.dp, vertical = 16.dp), 18.sp, 24.dp)
    }
    val (padding, fontSize, indicatorSize) = sizeStyles

    val buttonEnabled = enabled && !loading

    when (variant) {
        ButtonVariant.Primary -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = buttonEnabled,
                contentPadding = padding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                ButtonContent(loading, title, fontSize, indicatorSize, MaterialTheme.colorScheme.onPrimary)
            }
        }
        ButtonVariant.Secondary -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = buttonEnabled,
                contentPadding = padding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                ButtonContent(loading, title, fontSize, indicatorSize, MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        ButtonVariant.Outline -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = buttonEnabled,
                contentPadding = padding,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (buttonEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            ) {
                ButtonContent(loading, title, fontSize, indicatorSize, MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun ButtonContent(
    loading: Boolean,
    title: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    indicatorSize: androidx.compose.ui.unit.Dp,
    textColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(indicatorSize),
                color = textColor,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = title, fontSize = fontSize, color = textColor)
    }
}
