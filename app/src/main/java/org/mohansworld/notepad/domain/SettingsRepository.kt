package org.mohansworld.notepad.domain

import kotlinx.coroutines.flow.Flow

/**
 * Defines the contract for managing the application's user-configurable settings.
 *
 * This interface is a core component of the domain layer, abstracting the data source
 * for settings away from the rest of the application. It ensures that Use Cases and other
 * domain components are not concerned with *how* settings are stored (e.g., in SharedPreferences,
 * a database, or a remote server).
 *
 * Implementations of this interface belong in the `infrastructure` layer.
 */
interface SettingsRepository {

    /**
     * Retrieves the application settings as a reactive stream.
     *
     * This function returns a [Flow], which allows callers (typically Use Cases consumed by ViewModels)
     * to observe changes to the settings in real-time. The flow will emit the current settings
     * upon collection and will automatically emit new values whenever the settings are updated.
     *
     * @return A [Flow] that emits [NotepadSettings] objects.
     */
    fun getSettings(): Flow<NotepadSettings>

    /**
     * Updates and persists the application settings.
     *
     * This is a suspend function because it may involve I/O operations (like writing to disk)
     * that should not block the main thread.
     *
     * @param settings The [NotepadSettings] object containing the new values to be saved.
     */
    suspend fun updateSettings(settings: NotepadSettings)
}