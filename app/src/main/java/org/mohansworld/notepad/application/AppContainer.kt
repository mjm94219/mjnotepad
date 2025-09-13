package org.mohansworld.notepad.application

import android.content.Context
import org.mohansworld.notepad.domain.FileRepository
import org.mohansworld.notepad.domain.GetSettingsUseCase
import org.mohansworld.notepad.domain.OpenFileUseCase
import org.mohansworld.notepad.domain.SaveFileUseCase
import org.mohansworld.notepad.domain.SettingsRepository
import org.mohansworld.notepad.domain.UpdateSettingsUseCase
import org.mohansworld.notepad.infrastructure.FileRepositoryImpl
import org.mohansworld.notepad.infrastructure.SettingsDataSource
import org.mohansworld.notepad.infrastructure.SettingsRepositoryImpl

/**
 * A simple dependency injection container that creates and provides instances of repositories
 * and use cases throughout the application.
 *
 * This container is instantiated once in the NotepadApp class and lives for the entire
 * duration of the application, ensuring that all provided dependencies are singletons.
 *
 * The `by lazy` delegate is used for all properties to ensure that objects are only created
 * the first time they are accessed, not when the AppContainer is initialized. This improves
 * performance and reduces memory usage on app startup.
 *
 * @param context The application context, required for creating data sources that need
 *                access to the file system or SharedPreferences.
 */
class AppContainer(context: Context) {

    // --- INFRASTRUCTURE LAYER ---

    /**
     * Data source for handling app settings via SharedPreferences.
     * This is kept private as its logic is fully encapsulated by the [settingsRepository].
     */
    private val settingsDataSource: SettingsDataSource by lazy {
        SettingsDataSource(context)
    }

    /**
     * Repository for handling all file-related operations (open, save).
     * Implements the [FileRepository] interface defined in the domain layer.
     */
    private val fileRepository: FileRepository by lazy {
        FileRepositoryImpl(context)
    }

    /**
     * Repository for handling all settings-related operations (get, update).
     * It serves as the single source of truth for app settings and abstracts away the
     * underlying data source ([settingsDataSource]).
     */
    private val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(settingsDataSource)
    }


    // --- DOMAIN LAYER (USE CASES) ---

    /** Use case to retrieve the current application settings. */
    val getSettingsUseCase: GetSettingsUseCase by lazy {
        GetSettingsUseCase(settingsRepository)
    }

    /** Use case to update and persist application settings. */
    val updateSettingsUseCase: UpdateSettingsUseCase by lazy {
        UpdateSettingsUseCase(settingsRepository)
    }

    /** Use case to open a text file from storage. */
    val openFileUseCase: OpenFileUseCase by lazy {
        OpenFileUseCase(fileRepository)
    }

    /** Use case to save text content to a file in storage. */
    val saveFileUseCase: SaveFileUseCase by lazy {
        SaveFileUseCase(fileRepository)
    }
}