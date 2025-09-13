package org.mohansworld.notepad.domain

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * A data model representing all user-configurable settings for the notepad application.
 *
 * This class acts as a single source of truth for the application's configuration.
 * Being a `data class`, it provides useful, auto-generated functions like `copy()`,
 * `equals()`, `hashCode()`, and `toString()`, which are ideal for managing state.
 *
 * The properties are immutable (`val`) to promote safer state management practices.
 * When a setting needs to be changed, a new instance of this class is created
 * using the `copy()` method, for example: `currentSettings.copy(fontSize = 16.sp)`.
 *
 * Sensible default values are provided for when the application is first launched
 * or if settings cannot be loaded.
 */
data class NotepadSettings(
    /**
     * The font size to be used in the main text editor.
     * Represented as a [TextUnit] for Jetpack Compose compatibility.
     */
    val fontSize: TextUnit = 14.sp,

    /**
     * The font family to be used in the main text editor.
     * Defaults to a monospaced font for a classic text editor feel.
     */
    val fontFamily: FontFamily = FontFamily.Monospace,

    /**
     * The application's visual theme, as defined by the [AppTheme] enum.
     * Defaults to following the system's theme.
     */
    val theme: AppTheme = AppTheme.SYSTEM
)