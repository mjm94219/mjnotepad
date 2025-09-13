package org.mohansworld.notepad.ui.settings

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.mohansworld.notepad.domain.AppTheme
import org.mohansworld.notepad.domain.GetSettingsUseCase
import org.mohansworld.notepad.domain.NotepadSettings
import org.mohansworld.notepad.domain.UpdateSettingsUseCase

/**
 * The ViewModel for the [SettingsScreen].
 *
 * This class is responsible for managing the state of the settings screen and handling
 * user interactions. It follows the Unidirectional Data Flow (UDF) pattern by:
 * 1. Exposing the current settings state as a read-only [StateFlow].
 * 2. Providing public functions that the UI can call to signal user events (e.g., changing a setting).
 *
 * It interacts with the domain layer via Use Cases to fetch and persist settings,
 * decoupling the UI from the data layer.
 *
 * @param getSettingsUseCase The use case for retrieving the settings stream.
 * @param updateSettingsUseCase The use case for persisting updated settings.
 */
class SettingsViewModel(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateSettingsUseCase: UpdateSettingsUseCase
) : ViewModel() {

    /**
     * A public, read-only [StateFlow] that emits the current [NotepadSettings].
     * The UI layer collects this flow to reactively display the current settings.
     *
     * The `stateIn` operator converts the cold `Flow` from the use case into a hot `StateFlow`,
     * which shares the latest value with all collectors and keeps the upstream flow active
     * for 5 seconds after the last collector disappears.
     */
    val settings: StateFlow<NotepadSettings> = getSettingsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NotepadSettings() // Provide a default initial value
        )

    /**
     * Handles the event when the user changes the font size.
     * @param newSize The new font size selected by the user.
     */
    fun onFontSizeChange(newSize: TextUnit) {
        updateSettings { it.copy(fontSize = newSize) }
    }

    /**
     * Handles the event when the user changes the font family.
     * @param newFamily The new font family selected by the user.
     */
    fun onFontFamilyChange(newFamily: FontFamily) {
        updateSettings { it.copy(fontFamily = newFamily) }
    }

    /**
     * Handles the event when the user changes the application theme.
     * @param newTheme The new theme selected by the user.
     */
    fun onThemeChange(newTheme: AppTheme) {
        updateSettings { it.copy(theme = newTheme) }
    }

    /**
     * A private helper function that centralizes the logic for updating the settings.
     *
     * It launches a coroutine, gets the current settings state, applies a transformation
     * to it, and then passes the new state to the [updateSettingsUseCase] for persistence.
     * This avoids duplicating the `viewModelScope.launch` and `updateSettingsUseCase` call.
     *
     * @param transform A lambda function that takes the current [NotepadSettings] and returns
     *                  the modified [NotepadSettings].
     */
    private fun updateSettings(transform: (NotepadSettings) -> NotepadSettings) {
        viewModelScope.launch {
            val newSettings = transform(settings.value)
            updateSettingsUseCase(newSettings)
        }
    }
}