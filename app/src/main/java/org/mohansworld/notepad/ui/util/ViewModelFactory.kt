package org.mohansworld.notepad.ui.util

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.mohansworld.notepad.application.AppContainer
import org.mohansworld.notepad.ui.editor.NotepadViewModel
import org.mohansworld.notepad.ui.settings.SettingsViewModel

/**
 * A custom factory for creating [ViewModel] instances with dependencies.
 *
 * Android's default ViewModel provider can only instantiate ViewModels with no-argument constructors.
 * This factory is essential for a Clean Architecture setup, as it allows us to manually construct
 * our ViewModels and inject the required dependencies (Use Cases) from the [AppContainer].
 *
 * The factory is instantiated in the `MainActivity` and passed to the `viewModel()` composable function,
 * ensuring that all ViewModels are created with the correct dependencies from a single source.
 *
 * The `@Suppress("UNCHECKED_CAST")` annotation is necessary and safe here because the `when` block
 * guarantees that we only cast to type `T` after confirming that `modelClass` is assignable from
 * the specific ViewModel class we are creating.
 *
 * @param container The application's dependency container, which holds instances of repositories
 *                  and use cases.
 */
@Suppress("UNCHECKED_CAST")
class ViewModelFactory(private val container: AppContainer, private val application: Application) : ViewModelProvider.Factory {

    /**
     * Creates a new instance of the given [ViewModel] class.
     *
     * This method is called by the ViewModel framework when a ViewModel is requested. It checks
     * the requested `modelClass` and, if it's a known ViewModel, constructs it with its
     * required dependencies from the [container].
     *
     * @param T The type of the ViewModel to be created.
     * @param modelClass The `Class` of the ViewModel to create.
     * @return A newly created ViewModel instance of type [T].
     * @throws IllegalArgumentException if the `modelClass` is unknown to this factory.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            // Check if the requested ViewModel is NotepadViewModel
            modelClass.isAssignableFrom(NotepadViewModel::class.java) -> {
                NotepadViewModel(
                    application = application,
                    getSettingsUseCase = container.getSettingsUseCase,
                    openFileUseCase = container.openFileUseCase,
                    saveFileUseCase = container.saveFileUseCase
                ) as T // Safe cast because of the isAssignableFrom check
            }

            // Check if the requested ViewModel is SettingsViewModel
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(
                    getSettingsUseCase = container.getSettingsUseCase,
                    updateSettingsUseCase = container.updateSettingsUseCase
                ) as T // Safe cast
            }

            // If the ViewModel class is not recognized, throw an exception.
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}