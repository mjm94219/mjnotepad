package org.mohansworld.notepad.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * This file defines the specific color palette for the MJ-Notepad application.
 *
 * The color names follow the Material Design 3 convention, describing their role
 * within the color scheme rather than their literal hue. This makes it easy to
 * swap out palettes and understand their purpose in the Theme.kt file.
 *
 * Each color role has a corresponding "On" color (e.g., Primary and OnPrimary),
 * which is designed to be legible when drawn on top of the base color.
 */

//
// Light Theme Color Palette
//

/** The primary color, used for key components like buttons and active indicators. */
val md_theme_light_primary = Color(0xFF6650a4)
/** Color for text and icons displayed on top of the primary color. */
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
/** A less prominent color for components that need to stand out but not as much as primary. */
val md_theme_light_secondary = Color(0xFF625b71)
/** Color for text and icons displayed on top of the secondary color. */
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
/** A tertiary color used for contrasting accents. */
val md_theme_light_tertiary = Color(0xFF7D5260)
/** Color for text and icons displayed on top of the tertiary color. */
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
/** The background color for the majority of the app's content. */
val md_theme_light_background = Color(0xFFFFFBFE)
/** Color for text and icons displayed on top of the background color. */
val md_theme_light_onBackground = Color(0xFF1C1B1F)
/** The color of surfaces like cards, sheets, and menus. */
val md_theme_light_surface = Color(0xFFFFFBFE)
/** Color for text and icons displayed on top of surfaces. */
val md_theme_light_onSurface = Color(0xFF1C1B1F)


//
// Dark Theme Color Palette
//

/** The primary color for the dark theme. */
val md_theme_dark_primary = Color(0xFFD0BCFF)
/** Color for text and icons displayed on top of the dark theme's primary color. */
val md_theme_dark_onPrimary = Color(0xFF381E72)
/** The secondary color for the dark theme. */
val md_theme_dark_secondary = Color(0xFFCCC2DC)
/** Color for text and icons displayed on top of the dark theme's secondary color. */
val md_theme_dark_onSecondary = Color(0xFF332D41)
/** The tertiary color for the dark theme. */
val md_theme_dark_tertiary = Color(0xFFEFB8C8)
/** Color for text and icons displayed on top of the dark theme's tertiary color. */
val md_theme_dark_onTertiary = Color(0xFF492532)
/** The background color for the dark theme. */
val md_theme_dark_background = Color(0xFF1C1B1F)
/** Color for text and icons displayed on top of the dark theme's background color. */
val md_theme_dark_onBackground = Color(0xFFE6E1E5)
/** The color of surfaces in the dark theme. */
val md_theme_dark_surface = Color(0xFF1C1B1F)
/** Color for text and icons displayed on top of dark theme surfaces. */
val md_theme_dark_onSurface = Color(0xFFE6E1E5)