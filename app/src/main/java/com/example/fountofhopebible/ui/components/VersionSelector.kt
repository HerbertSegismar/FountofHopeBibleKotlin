package com.example.fountofhopebible.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.fountofhopebible.utils.getVersionDescription
import com.example.fountofhopebible.utils.getVersionDisplayName

@Composable
fun VersionSelector(
    currentVersion: String,
    selectedVersion: String?,
    availableVersions: List<String>,
    onVersionSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = "Bible Version",
    description: String? = "Choose your preferred Bible translation",
    showActiveIndicator: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val activeSelectedVersion = selectedVersion ?: currentVersion

    Column(modifier = modifier) {
        if (!title.isNullOrEmpty() || !description.isNullOrEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.medium.copy(bottomStart = CornerSize(0.dp), bottomEnd = CornerSize(0.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (!title.isNullOrEmpty()) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                    }
                    if (!description.isNullOrEmpty()) {
                        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                    }
                }
            }
        }

        Surface(
            shape = MaterialTheme.shapes.medium.copy(topStart = CornerSize(0.dp), topEnd = CornerSize(0.dp)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column {
                availableVersions.forEachIndexed { index, version ->
                    val isSelected = activeSelectedVersion == version
                    val isCurrentlyActive = currentVersion == version

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = enabled && !loading) { onVersionSelect(version) }
                            .alpha(if (enabled) 1f else 0.6f)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent)
                            .border(width = if(isSelected) 4.dp else 0.dp, color = if(isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = getVersionDisplayName(version),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = getVersionDescription(version),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (showActiveIndicator && isCurrentlyActive) {
                                Text("Currently active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (isSelected && loading) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Switching...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                }
                            }
                        }
                        if (isSelected && !loading) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (index < availableVersions.size - 1) {
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}