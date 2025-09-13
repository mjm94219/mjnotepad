package org.mohansworld.notepad.ui.editor

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mohansworld.notepad.domain.GetSettingsUseCase
import org.mohansworld.notepad.domain.NotepadSettings
import org.mohansworld.notepad.domain.OpenFileUseCase
import org.mohansworld.notepad.domain.SaveFileUseCase

/**
 * Represents the complete, self-contained state of the NotepadScreen.
 *
 * Using a single data class for UI state is a best practice in modern Android development.
 * It ensures that the state is immutable and that updates are atomic and predictable.
 *
 * @property textFieldValue The current text and selection state of the editor.
 * @property settings The user-configurable settings like font size and theme.
 * @property currentFileUri The URI of the currently open file, or null if it's a new/untitled file.
 * @property snackbarMessage A message to be displayed in a Snackbar. Null if no message should be shown.
 */
data class NotepadUiState(
    val textFieldValue: TextFieldValue = TextFieldValue(""),
    val settings: NotepadSettings = NotepadSettings(),
    val currentFileUri: Uri? = null,
    val currentFilePath: String? = null,
    val hasUnsavedChanges: Boolean = false,
    val snackbarMessage: String? = null
)

/**
 * The ViewModel for the [NotepadScreen].
 *
 * This class is responsible for holding and managing all UI-related state for the editor screen.
 * It interacts with the domain layer (Use Cases) to perform business logic and updates the
 * UI state, which is then observed by the Composable UI.
 *
 * It follows the Unidirectional Data Flow (UDF) pattern:
 * - State flows down from the ViewModel to the UI.
 * - Events flow up from the UI to the ViewModel.
 *
 * @param getSettingsUseCase Use case for retrieving application settings.
 * @param openFileUseCase Use case for opening a file from storage.
 * @param saveFileUseCase Use case for saving a file to storage.
 * @param application The Application context, required by AndroidViewModel.
 */
class NotepadViewModel(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val openFileUseCase: OpenFileUseCase,
    private val saveFileUseCase: SaveFileUseCase,
    application: Application // Add application as a constructor parameter
) : AndroidViewModel(application) { // Pass application to the superclass constructor

    // A private MutableStateFlow that holds the entire UI state.
    private val _uiState = MutableStateFlow(NotepadUiState())
    private val context: Context = getApplication<Application>().applicationContext
    // A public, read-only StateFlow that the UI can observe.
    val uiState = _uiState.asStateFlow()

    init {
        // Observe the settings flow from the use case as soon as the ViewModel is created.
        // When new settings are emitted, update the uiState.
        getSettingsUseCase()
            .onEach { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
            .launchIn(viewModelScope)
    }

    // --- Event Handlers ---

    /**
     * Called when the text in the editor changes.
     */
    fun onTextChanged(newValue: TextFieldValue) {
        _uiState.update {
            it.copy(
                textFieldValue = newValue,
                hasUnsavedChanges = true
            )
        }
    }

    /**
     * Called when the user requests to clear the snackbar message.
     */
    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }


    // --- Business Logic ---

    /**
     * Resets the editor to a new, empty file state.
     */
    fun newFile() {
        _uiState.update {
            it.copy(
                textFieldValue = TextFieldValue(""),
                currentFileUri = null,
                currentFilePath = null,
                hasUnsavedChanges = false
            )
        }
    }

    /**
     * Opens a file from the given URI and updates the UI state with its content.
     */
    fun openFile(uri: Uri) {
        viewModelScope.launch {
            openFileUseCase(uri)
                .onSuccess { content ->
                    _uiState.update {
                        it.copy(
                            textFieldValue = TextFieldValue(content),
                            currentFileUri = uri,
                            currentFilePath = getPathFromUri(uri),
                            hasUnsavedChanges = false,
                            snackbarMessage = "File opened successfully"
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(snackbarMessage = "Error opening file: ${exception.message}")
                    }
                }
        }
    }

    /**
     * Saves the current content to the given URI.
     */
    fun saveFile(uri: Uri, content: String) {
        viewModelScope.launch {
            saveFileUseCase(uri, content)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            currentFileUri = uri,
                            currentFilePath = getPathFromUri(uri),
                            hasUnsavedChanges = false,
                            snackbarMessage = "File saved successfully"
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(snackbarMessage = "Error saving file: ${exception.message}")
                    }
                }
        }
    }

    /**
     * Selects the word at the current cursor position. Does nothing if text is already selected.
     */
    fun selectWord() {
        val currentState = _uiState.value
        val text = currentState.textFieldValue.text
        val selection = currentState.textFieldValue.selection

        // Only act if the cursor is not selecting a range of text.
        if (selection.collapsed && selection.start < text.length) {
            val cursorPosition = selection.start
            var start = cursorPosition
            // Find the start of the word by moving backwards.
            while (start > 0 && text[start - 1].isLetterOrDigit()) {
                start--
            }
            var end = cursorPosition
            // Find the end of the word by moving forwards.
            while (end < text.length && text[end].isLetterOrDigit()) {
                end++
            }

            _uiState.update {
                it.copy(
                    textFieldValue = it.textFieldValue.copy(
                        selection = TextRange(start, end)
                    )
                )
            }
        }
    }

    /**
     * Selects all text in the editor.
     */
    fun selectAll() {
        _uiState.update {
            val fullTextRange = TextRange(0, it.textFieldValue.text.length)
            it.copy(
                textFieldValue = it.textFieldValue.copy(selection = fullTextRange)
            )
        }
    }

    private fun getPathFromUri(uri: Uri): String {
        val fileName = uri.lastPathSegment ?: "untitled.txt"
        // Use a variable to hold the result of the cursor query.
        // Initialize it to a default value (like uri.path or fileName).
        var resultPath: String = uri.path ?: fileName

        try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        resultPath = it.getString(nameIndex)
                    }
                }
            }
        } catch (e: Exception) {
            // Log the exception if needed, but the default resultPath will be used.
            // Log.e("NotepadViewModel", "Error getting path from URI", e)
        }
        return resultPath // Always return the resultPath
    }
}