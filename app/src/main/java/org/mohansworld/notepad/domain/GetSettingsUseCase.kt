package org.mohansworld.notepad.domain

import kotlinx.coroutines.flow.Flow

/**
 * Encapsulates the business logic for retrieving the application's settings as a reactive stream.
 *
 * In Clean Architecture, a Use Case (or Interactor) represents a single, discrete business action.
 * This class decouples the ViewModel (presentation layer) from the specifics of the data layer
 * (the repository implementation), providing a clean and stable API for the ViewModel to use.
 *
 * The use of the `operator fun invoke` allows an instance of this class to be called as if it
 * were a function, for example: `getSettingsUseCase()`.
 *
 * @param settingsRepository The repository that provides access to the settings data. This Use Case
 *                           depends on the abstraction ([SettingsRepository]) rather than a
 *                           concrete implementation.
 */
class GetSettingsUseCase(private val settingsRepository: SettingsRepository) {

    /**
     * Executes the use case to retrieve the settings stream.
     *
     * @return A [Flow] that emits the current [NotepadSettings] upon collection
     *         and any subsequent updates to the settings. This allows the UI to
     *         reactively observe and display changes automatically.
     */
    operator fun invoke(): Flow<NotepadSettings> = settingsRepository.getSettings()
}