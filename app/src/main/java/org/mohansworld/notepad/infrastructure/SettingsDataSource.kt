package org.mohansworld.notepad.infrastructure

import android.content.Context
import androidx.compose.ui.text.font.FontFamily
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.mohansworld.notepad.domain.AppTheme

/**
 * A sealed interface to provide a type-safe representation of supported font families.
 * This avoids the use of "magic strings" when saving to and retrieving from SharedPreferences.
 */
private sealed interface SupportedFontFamily {
    val name: String
    val composeFontFamily: FontFamily

    data object Monospace : SupportedFontFamily {
        override val name = "Monospace"
        override val composeFontFamily = FontFamily.Monospace
    }
    data object SansSerif : SupportedFontFamily {
        override val name = "SansSerif"
        override val composeFontFamily = FontFamily.SansSerif
    }
    data object Serif : SupportedFontFamily {
        override val name = "Serif"
        override val composeFontFamily = FontFamily.Serif
    }

    companion object {
        val all = listOf(Monospace, SansSerif, Serif)
        fun from(fontFamily: FontFamily): SupportedFontFamily {
            return all.find { it.composeFontFamily == fontFamily } ?: Monospace
        }
    }
}


/**
 * Manages the persistence of application settings using Android's SharedPreferences.
 *
 * This class acts as the lowest-level data source in the infrastructure layer. It is responsible for
 * the direct read/write operations to persistent storage. It exposes settings as StateFlows
 * to allow other parts of the application (specifically the `SettingsRepositoryImpl`) to react to changes.
 *
 * The backing property pattern (`_fontSize` / `fontSize`) is used to expose a read-only
 * StateFlow to consumers while keeping the mutable version private to this class.
 *
 * @param context The application context, required to access SharedPreferences.
 */
class SettingsDataSource(context: Context) {
    /**
     * Private instance of SharedPreferences, scoped to this data source.
     */
    private val prefs = context.getSharedPreferences("notepad_settings", Context.MODE_PRIVATE)

    // --- StateFlow Properties ---

    private val _fontSize = MutableStateFlow(prefs.getFloat(KEY_FONT_SIZE, 14f))
    /** A reactive stream that emits the current font size. */
    val fontSize = _fontSize.asStateFlow()

    private val _fontFamilyName = MutableStateFlow(prefs.getString(KEY_FONT_FAMILY, SupportedFontFamily.Monospace.name)!!)
    /** A reactive stream that emits the name of the current font family as a String. */
    val fontFamilyName = _fontFamilyName.asStateFlow()

    private val _themeName = MutableStateFlow(prefs.getString(KEY_THEME, AppTheme.SYSTEM.name)!!)
    /** A reactive stream that emits the name of the current theme as a String. */
    val themeName = _themeName.asStateFlow()

    // --- Update Functions ---

    /**
     * Persists the new font size to SharedPreferences and updates the [fontSize] flow.
     * The `edit` extension function ensures the transaction is atomic.
     *
     * @param size The new font size value to save.
     */
    fun updateFontSize(size: Float) {
        prefs.edit { putFloat(KEY_FONT_SIZE, size) }
        _fontSize.value = size
    }

    /**
     * Persists the selected font family to SharedPreferences and updates the [fontFamilyName] flow.
     * It uses the [SupportedFontFamily] sealed interface to ensure type safety.
     *
     * @param fontFamily The [FontFamily] object to save.
     */
    fun updateFontFamily(fontFamily: FontFamily) {
        val supportedFamily = SupportedFontFamily.from(fontFamily)
        prefs.edit { putString(KEY_FONT_FAMILY, supportedFamily.name) }
        _fontFamilyName.value = supportedFamily.name
    }

    /**
     * Persists the selected theme to SharedPreferences and updates the [themeName] flow.
     *
     * @param theme The [AppTheme] enum value to save.
     */
    fun updateTheme(theme: AppTheme) {
        prefs.edit { putString(KEY_THEME, theme.name) }
        _themeName.value = theme.name
    }

    /**
     * Companion object holding the constant keys for SharedPreferences.
     * Keeping these keys private ensures that this data source is the only class
     * that knows or cares about the specific storage key names.
     */
    companion object {
        private const val KEY_FONT_SIZE = "font_size"
        private const val KEY_FONT_FAMILY = "font_family"
        private const val KEY_THEME = "theme"
    }
}