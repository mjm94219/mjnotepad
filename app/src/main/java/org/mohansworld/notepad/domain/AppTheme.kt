package org.mohansworld.notepad.domain

/**
 * Represents the available theme options for the application.
 *
 * This enum provides a type-safe way to manage and persist the user's selected theme,
 * ensuring that only valid options can be used throughout the app's domain and UI layers.
 */
enum class AppTheme {
    /**
     * Forces the application to use a light theme, regardless of the system setting.
     */
    LIGHT,

    /**
     * Forces the application to use a dark theme, regardless of the system setting.
     */
    DARK,

    /**
     * The application's theme will follow the Android system's light or dark theme setting.
     * This is typically the default option.
     */
    SYSTEM
}