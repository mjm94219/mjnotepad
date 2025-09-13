package org.mohansworld.notepad.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Defines the light color scheme for the application using the semantically named colors
 * from Color.kt. This centralizes the theme definition and makes it easy to understand
 * how colors are applied.
 */
private val LightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    // Other default colors can be overridden here as needed
)

/**
 * Defines the dark color scheme for the application using the semantically named colors
 * from Color.kt.
 */
private val DarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    // Other default colors can be overridden here as needed
)

/**
 * The main theme Composable for the MJ-Notepad application.
 *
 * This function wraps the entire UI, providing a consistent [MaterialTheme] which includes
 * color schemes, typography, and shapes. It also handles system UI styling, such as the
 * status bar color, and supports dynamic theming on Android 12+.
 *
 * @param darkTheme Whether the application should be in a dark theme. This is controlled by the
 *                  user's choice in the settings screen, which can be Dark, Light, or System.
 * @param dynamicColor Whether to use the device's dynamic color palette (Material You).
 *                     Enabled by default on supported Android versions (12+).
 * @param content The root Composable content of the application to which this theme will be applied.
 */
@Composable
fun NotepadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Enable Material You by default
    content: @Composable () -> Unit
) {
    // Determine the color scheme based on dynamic color support and the dark theme flag.
    val colorScheme = when {
        dynamicColor -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // A SideEffect to handle system UI changes (like status bar color) that need to run
    // after composition has completed.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Set the status bar color to match the primary theme color.
            window.statusBarColor = colorScheme.primary.toArgb()
            // Set the status bar icons (clock, battery) to be light or dark based on the theme.
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    // Apply the chosen color scheme, typography, and content to the MaterialTheme.
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}