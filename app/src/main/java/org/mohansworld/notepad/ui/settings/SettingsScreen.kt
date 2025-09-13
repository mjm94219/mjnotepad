package org.mohansworld.notepad.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mohansworld.notepad.R
import org.mohansworld.notepad.domain.AppTheme

/**
 * A data class to provide a type-safe representation of a font family option in the UI.
 * This avoids "magic strings" and couples the display name with the actual FontFamily object.
 */
private data class FontFamilyOption(val name: String, val fontFamily: FontFamily)

/**
 * The list of available font family options for the user to select from.
 * Defined once as a constant to be reused.
 */
private val fontFamilyOptions = listOf(
    FontFamilyOption("Monospace", FontFamily.Monospace),
    FontFamilyOption("Sans Serif", FontFamily.SansSerif),
    FontFamilyOption("Serif", FontFamily.Serif)
)

/**
 * The main Composable for the settings screen.
 *
 * This screen is stateful, observing the [SettingsViewModel] to display the current settings
 * and calling the ViewModel's methods to update them upon user interaction.
 *
 * @param viewModel The ViewModel that holds and manages the settings state.
 * @param onNavigateUp A callback function to be invoked when the user presses the back button,
 *                     used to navigate back to the previous screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateUp: () -> Unit
) {
    // Observe the settings state flow from the ViewModel.
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            // A standard TopAppBar with a title and a back navigation button.
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        // The main content area, with padding applied from the Scaffold.
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp) // Increased spacing for better separation
        ) {
            // Each setting is encapsulated in its own stateless Composable.
            FontSizeSetting(
                currentSize = settings.fontSize.value,
                onSizeChange = { newSize -> viewModel.onFontSizeChange(newSize.sp) }
            )
            FontFamilySetting(
                currentFamily = settings.fontFamily,
                onFamilyChange = viewModel::onFontFamilyChange
            )
            ThemeSetting(
                currentTheme = settings.theme,
                onThemeChange = viewModel::onThemeChange
            )
        }
    }
}

/**
 * A stateless Composable for adjusting the font size via a slider.
 *
 * @param currentSize The current font size value.
 * @param onSizeChange A callback that provides the new font size when the slider is moved.
 */
@Composable
private fun FontSizeSetting(currentSize: Float, onSizeChange: (Float) -> Unit) {
    Column {
        Text(
            text = stringResource(R.string.setting_font_size, currentSize.toInt()),
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = currentSize,
            onValueChange = onSizeChange,
            valueRange = 10f..30f,
            steps = 19 // (30 - 10) - 1 = 19 steps for integer increments.
        )
    }
}

/**
 * A stateless Composable for selecting the font family from a dropdown menu.
 *
 * @param currentFamily The currently selected [FontFamily].
 * @param onFamilyChange A callback that provides the newly selected [FontFamily].
 */
@Composable
private fun FontFamilySetting(currentFamily: FontFamily, onFamilyChange: (FontFamily) -> Unit) {
    // State for managing whether the dropdown menu is open or closed.
    var expanded by remember { mutableStateOf(false) }
    // Find the display name of the currently selected font.
    val currentOptionName = fontFamilyOptions.find { it.fontFamily == currentFamily }?.name ?: fontFamilyOptions.first().name

    Column {
        Text(text = stringResource(R.string.setting_font_family), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            // The clickable text that shows the current selection and opens the dropdown.
            Text(
                text = currentOptionName,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true }
                    .padding(8.dp),
                style = MaterialTheme.typography.bodyLarge
            )
            // The DropdownMenu that appears when 'expanded' is true.
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                fontFamilyOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.name) },
                        onClick = {
                            onFamilyChange(option.fontFamily)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/**
 * A stateless Composable for selecting the app theme using radio buttons.
 *
 * @param currentTheme The currently selected [AppTheme].
 * @param onThemeChange A callback that provides the newly selected [AppTheme].
 */
@Composable
private fun ThemeSetting(currentTheme: AppTheme, onThemeChange: (AppTheme) -> Unit) {
    // Get all possible enum values to iterate over them.
    val themes = AppTheme.entries

    Column {
        Text(text = stringResource(R.string.setting_theme), style = MaterialTheme.typography.titleMedium)
        themes.forEach { theme ->
            // A Row that is clickable to select the theme.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = { onThemeChange(theme) }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (theme == currentTheme),
                    onClick = { onThemeChange(theme) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Capitalize the first letter for better presentation.
                Text(text = theme.name.replaceFirstChar { it.uppercase() })
            }
        }
    }
}