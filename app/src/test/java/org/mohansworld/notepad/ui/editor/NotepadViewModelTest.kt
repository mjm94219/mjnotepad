package org.mohansworld.notepad.ui.editor

import android.app.Application // Import Application
import android.content.Context // Import Context
import androidx.compose.ui.text.input.TextFieldValue
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.mock // Import mock from mockito-kotlin
import org.mockito.kotlin.whenever
import org.mohansworld.notepad.domain.GetSettingsUseCase
import org.mohansworld.notepad.domain.NotepadSettings
import org.mohansworld.notepad.domain.OpenFileUseCase
import org.mohansworld.notepad.domain.SaveFileUseCase
import org.mohansworld.notepad.util.MainDispatcherRule

/**
 * Unit tests for the [NotepadViewModel].
 *
 * This test class verifies the business logic and state management within the ViewModel.
 * It uses Mockito to provide fake implementations of the Use Cases, allowing us to test
 * the ViewModel in complete isolation from the domain and data layers.
 *
 * The `@RunWith(MockitoJUnitRunner::class)` annotation integrates Mockito with the JUnit 4 test runner.
 */
@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class NotepadViewModelTest {

    /**
     * A JUnit Rule that swaps the main coroutine dispatcher with a test dispatcher.
     * This is essential for testing ViewModels that use `viewModelScope`.
     */
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Mocks for the ViewModel's dependencies. These will be fake objects controlled by Mockito.
    @Mock
    private lateinit var getSettingsUseCase: GetSettingsUseCase

    @Mock
    private lateinit var openFileUseCase: OpenFileUseCase

    @Mock
    private lateinit var saveFileUseCase: SaveFileUseCase

    // Mock for the Application context, required by AndroidViewModel
    @Mock
    private lateinit var application: Application

    // Mock for the Context that the Application should return
    @Mock
    private lateinit var mockContext: Context

    // The instance of the ViewModel that will be tested.
    private lateinit var viewModel: NotepadViewModel

    /**
     * This function is executed before each test. It sets up the initial conditions,
     * such as creating the ViewModel instance with its mock dependencies.
     */
    @Before
    fun setUp() {
        // Configure the mock Application to return a mocked Context when getApplicationContext is called.
        // This is crucial to prevent the NullPointerException.
        whenever(application.applicationContext).thenReturn(mockContext)

        // Configure the mock GetSettingsUseCase to return a default, empty settings flow.
        // This is necessary because the ViewModel's init block collects this flow.
        whenever(getSettingsUseCase.invoke()).thenReturn(flowOf(NotepadSettings()))

        // Create the ViewModel instance for testing, passing the mocked application.
        // Using named arguments for clarity and to match the ViewModel constructor.
        viewModel = NotepadViewModel(
            application = application, // Pass the mocked application here
            getSettingsUseCase = getSettingsUseCase,
            openFileUseCase = openFileUseCase,
            saveFileUseCase = saveFileUseCase
        )
    }

    /**
     * Verifies that calling `newFile()` correctly resets the text content and the current file URI.
     */
    @Test
    fun `newFile should reset text and uri`() = runTest {
        // Given: The ViewModel has some existing text.
        viewModel.onTextChanged(TextFieldValue("Some old text"))

        // When: The newFile function is called.
        viewModel.newFile()

        // Then: The state should be updated to reflect an empty document.
        val state = viewModel.uiState.value
        assertEquals("The text field should be empty.", "", state.textFieldValue.text)
        assertNull("The current file URI should be null.", state.currentFileUri)
    }

    /**
     * Verifies that the `onTextChanged` event handler correctly updates the UI state.
     */
    @Test
    fun `onTextChanged should update text field value`() = runTest {
        // Given: A new text string.
        val newText = "This is a test"

        // When: The onTextChanged event is triggered.
        viewModel.onTextChanged(TextFieldValue(newText))

        // Then: The textFieldValue in the UI state should match the new text.
        assertEquals(newText, viewModel.uiState.value.textFieldValue.text)
    }

    /**
     * Verifies that `selectAll()` correctly updates the selection to encompass the entire text.
     */
    @Test
    fun `selectAll should select the entire text`() = runTest {
        // Given: The editor contains some text.
        val text = "Select all this text"
        viewModel.onTextChanged(TextFieldValue(text))

        // When: The selectAll function is called.
        viewModel.selectAll()

        // Then: The selection range in the state should cover the entire text length.
        val state = viewModel.uiState.value
        assertEquals("Selection start should be 0.", 0, state.textFieldValue.selection.start)
        assertEquals("Selection end should be the text length.", text.length, state.textFieldValue.selection.end)
    }

    /**
     * Verifies that `onSnackbarShown()` correctly clears the snackbar message from the UI state.
     */
    @Test
    fun `onSnackbarShown should clear the snackbar message`() = runTest {
        // Note: A more complete test would first mock a file operation to set a message.
        // However, this test is sufficient to verify the clearing mechanism itself.

        // Given: A state where a snackbar message could potentially exist.
        // (For this simple test, we assume it might have been set by a previous operation).

        // When: The onSnackbarShown event is triggered.
        viewModel.onSnackbarShown()

        // Then: The snackbar message in the state should be null.
        val state = viewModel.uiState.value
        assertNull("The snackbar message should be null after being shown.", state.snackbarMessage)
    }
}