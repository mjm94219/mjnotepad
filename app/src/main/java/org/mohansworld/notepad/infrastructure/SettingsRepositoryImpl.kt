package org.mohansworld.notepad.infrastructure

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.Flow
import org.mohansworld.notepad.domain.AppTheme
import org.mohansworld.notepad.domain.NotepadSettings
import org.mohansworld.notepad.domain.SettingsRepository

/**
 * An infrastructure-layer implementation of the [SettingsRepository] interface.
 *
 * This class serves as the mediator between the application's domain layer (Use Cases) and the
 * low-level data persistence logic (`SettingsDataSource`). Its primary responsibility is to
 * translate raw data from the data source (e.g., `Float`, `String`) into the rich domain model
 * ([NotepadSettings]) that the rest of the app understands, and vice-versa.
 *
 * @param dataSource The low-level data source that directly interacts with SharedPreferences.
 */
class SettingsRepositoryImpl(
    private val dataSource: SettingsDataSource
) : SettingsRepository {

    /**
     * Provides a reactive stream of the application's settings.
     *
     * This implementation uses `Flow.map` on a combined flow of raw data streams from the
     * `dataSource`. It listens for any change in the underlying raw data and maps the
     * latest values into a single, coherent [NotepadSettings] object.
     *
     * @return A [Flow] that emits the fully-formed [NotepadSettings] object whenever any
     *         of the underlying settings change.
     */
    override fun getSettings(): Flow<NotepadSettings> {
        // NOTE: The property names used here (e.g., fontFamilyName, themeName) assume the
        // refactoring from the SettingsDataSource review has been applied for consistency.
        return kotlinx.coroutines.flow.combine(
            dataSource.fontSize,
            dataSource.fontFamilyName,
            dataSource.themeName
        ) { size, familyName, themeName ->
            NotepadSettings(
                fontSize = size.sp,
                fontFamily = mapFontFamilyNameToComposeFontFamily(familyName),
                theme = AppTheme.valueOf(themeName)
            )
        }
    }

    /**
     * Persists a [NotepadSettings] object by breaking it down into primitive values
     * that can be stored by the [dataSource].
     *
     * @param settings The complete settings object to save.
     */
    override suspend fun updateSettings(settings: NotepadSettings) {
        dataSource.updateFontSize(settings.fontSize.value)
        dataSource.updateFontFamily(settings.fontFamily)
        dataSource.updateTheme(settings.theme)
    }

    /**
     * Safely maps the stored font family name (String) to its corresponding Compose [FontFamily] object.
     *
     * This private helper function encapsulates the mapping logic, removing "magic strings"
     * from the main business flow and providing a reliable default if the stored value is unexpected.
     *
     * @param name The name of the font family as stored in SharedPreferences.
     * @return The corresponding [FontFamily] object.
     */
    private fun mapFontFamilyNameToComposeFontFamily(name: String): FontFamily {
        return when (name) {
            "SansSerif" -> FontFamily.SansSerif
            "Serif" -> FontFamily.Serif
            else -> FontFamily.Monospace
        }
    }
}