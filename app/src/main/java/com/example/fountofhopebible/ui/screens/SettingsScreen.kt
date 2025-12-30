package com.example.fountofhopebible.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fountofhopebible.model.Book
import com.example.fountofhopebible.ui.components.ColorWheelPickerDialog
import com.example.fountofhopebible.ui.theme.AppTheme
import com.example.fountofhopebible.ui.theme.ColorScheme
import com.example.fountofhopebible.ui.viewmodels.MainViewModel
import com.example.fountofhopebible.ui.viewmodels.SettingsViewModel
import com.example.fountofhopebible.utils.AppFontFamily

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    mainViewModel: MainViewModel
) {
    val theme by settingsViewModel.theme.collectAsState()
    val colorScheme by settingsViewModel.colorScheme.collectAsState()
    val fontFamily by settingsViewModel.fontFamily.collectAsState()
    val fontSize by settingsViewModel.fontSize.collectAsState()
    val availableVersions by settingsViewModel.availableBibleVersions.collectAsState()
    val showColorPicker by settingsViewModel.showColorPicker.collectAsState()

    if (showColorPicker) {
        ColorWheelPickerDialog(
            onDismiss = { settingsViewModel.dismissColorPicker() },
            onColorSelected = { color ->
                settingsViewModel.setCustomColor(color)
                settingsViewModel.setColorScheme(ColorScheme.CUSTOM)
                settingsViewModel.dismissColorPicker()
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text("Settings", style = MaterialTheme.typography.headlineLarge) }
        item { HorizontalDivider() }

        item { SettingsSection("Display") }
        item { ThemeSelector(theme, settingsViewModel::setTheme) }
        item { ColorSchemeSelector(colorScheme, settingsViewModel::setColorScheme, settingsViewModel::showColorPicker) }
        item { FontFamilySelector(fontFamily, settingsViewModel::setFontFamily) }
        item { FontSizeSelector(fontSize, settingsViewModel::setFontSize) }

        item { HorizontalDivider() }

        item { SettingsSection("Bible Version") }
        item { VersionSelector(availableVersions, mainViewModel::switchVersion) }
    }
}

@Composable
private fun SettingsSection(title: String) {
    Text(text = title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp))
}

@Composable
private fun ThemeSelector(selectedTheme: AppTheme, onThemeChange: (AppTheme) -> Unit) {
    SettingItem(icon = Icons.Default.DarkMode, title = "Theme") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Light")
            Switch(checked = selectedTheme == AppTheme.DARK, onCheckedChange = { onThemeChange(if (it) AppTheme.DARK else AppTheme.LIGHT) })
            Text("Dark")
        }
    }
}

@Composable
private fun ColorSchemeSelector(selectedScheme: ColorScheme, onSchemeChange: (ColorScheme) -> Unit, onCustomClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    SettingItem(icon = Icons.Default.Palette, title = "Color Scheme") {
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(selectedScheme.name) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                ColorScheme.entries.forEach { scheme ->
                    DropdownMenuItem(
                        text = { Text(scheme.name) },
                        onClick = {
                        if (scheme == ColorScheme.CUSTOM) {
                            onCustomClick()
                        } else {
                            onSchemeChange(scheme)
                        }
                        expanded = false
                    })
                }
            }
        }
    }
}

@Composable
private fun FontFamilySelector(selectedFamily: AppFontFamily, onFamilyChange: (AppFontFamily) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    SettingItem(icon = Icons.Default.FontDownload, title = "Font Family") {
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(selectedFamily.name) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                AppFontFamily.entries.forEach { family ->
                    DropdownMenuItem(
                        text = { Text(family.name) },
                        onClick = {
                        onFamilyChange(family)
                        expanded = false
                    })
                }
            }
        }
    }
}

@Composable
private fun FontSizeSelector(fontSize: Int, onSizeChange: (Int) -> Unit) {
    SettingItem(title = "Font Size") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("A-")
            Slider(value = fontSize.toFloat(), onValueChange = { onSizeChange(it.toInt()) }, valueRange = 8f..50f)
            Text("A+")
        }
    }
}

@Composable
private fun VersionSelector(versions: List<Book>, onVersionChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    SettingItem(icon = Icons.Default.Book, title = "Bible Version") {
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text("Select Version") }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                versions.forEach { book ->
                    DropdownMenuItem(
                        text = { Text(book.long_name) },
                        onClick = {
                        onVersionChange(book.long_name)
                        expanded = false
                    })
                }
            }
        }
    }
}

@Composable
private fun SettingItem(icon: androidx.compose.ui.graphics.vector.ImageVector? = null, title: String, content: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        icon?.let {
            Icon(imageVector = it, contentDescription = null, modifier = Modifier.padding(end = 16.dp))
        }
        Text(text = title, modifier = Modifier.weight(1f))
        content()
    }
}
