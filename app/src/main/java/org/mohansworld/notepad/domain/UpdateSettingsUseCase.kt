package org.mohansworld.notepad.domain

/**
 * Encapsulates the business logic for updating and persisting the application's settings.
 *
 * This Use Case (or Interactor) provides a single, well-defined entry point for the
 * presentation layer (e.g., a ViewModel) to modify the settings. It decouples the ViewModel
 * from the implementation details of the data layer, adhering to Clean Architecture principles.
 *
 * The `operator fun invoke` allows an instance of this class to be called as if it were a function,
 * for example: `updateSettingsUseCase(newSettings)`.
 *
 * @param settingsRepository The repository responsible for the actual persistence of the settings.
 *                           This Use Case depends on the [SettingsRepository] abstraction.
 */
class UpdateSettingsUseCase(private val settingsRepository: SettingsRepository) {

    /**
     * Executes the use case to persist the new settings.
     *
     * This is a `suspend` function because the underlying repository operation may involve
     * I/O (like writing to disk) and should not block the main thread.
     *
     * @param settings The [NotepadSettings] object containing the new values to be saved.
     */
    suspend operator fun invoke(settings: NotepadSettings) =
        settingsRepository.updateSettings(settings)
}