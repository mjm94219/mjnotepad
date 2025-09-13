package org.mohansworld.notepad.ui.settings

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mohansworld.notepad.domain.AppTheme
import org.mohansworld.notepad.domain.GetSettingsUseCase
import org.mohansworld.notepad.domain.NotepadSettings
import org.mohansworld.notepad.domain.UpdateSettingsUseCase
import org.mohansworld.notepad.util.MainDispatcherRule

/**
 * Unit tests for the [SettingsViewModel].
 *
 * This test class focuses on verifying that the ViewModel correctly handles user events
 * for updating settings by calling the appropriate Use Case with the correct data.
 * It uses Mockito to fake the Use Cases, isolating the ViewModel's logic for testing.
 */
@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class SettingsViewModelTest {

    /**
     * A JUnit Rule that replaces the main coroutine dispatcher with a test dispatcher,
     * which is necessary for testing `viewModelScope`.
     */
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Mocks for the ViewModel's dependencies, which will be provided by Mockito.
    @Mock
    private lateinit var getSettingsUseCase: GetSettingsUseCase

    @Mock
    private lateinit var updateSettingsUseCase: UpdateSettingsUseCase

    // The instance of the ViewModel being tested.
    private lateinit var viewModel: SettingsViewModel

    // A constant representing the initial state for our tests.
    private val initialSettings = NotepadSettings(
        fontSize = 14.sp,
        fontFamily = FontFamily.Monospace,
        theme = AppTheme.SYSTEM
    )

    // A mutable flow to simulate the data stream from the GetSettingsUseCase.
    private val settingsFlow = MutableStateFlow(initialSettings)

    /**
     * Sets up the test environment before each test runs.
     */
    @Before
    fun setUp() {
        // Arrange: Configure the mock GetSettingsUseCase to return our test flow.
        whenever(getSettingsUseCase.invoke()).thenReturn(settingsFlow)

        // Arrange: Create the ViewModel with the mocked dependencies.
        viewModel = SettingsViewModel(getSettingsUseCase, updateSettingsUseCase)
    }

    /**
     * Verifies that the ViewModel's `settings` StateFlow correctly exposes the initial
     * value provided by the GetSettingsUseCase.
     */
    @Test
    fun `initial state should match the settings from the use case`() = runTest {
        // Assert: The ViewModel's state should be equal to the initial settings.
        assertEquals(
            "The initial settings state should match the value from the repository.",
            initialSettings,
            viewModel.settings.value
        )
    }

    /**
     * Verifies that when `onFontSizeChange` is called, the ViewModel invokes the
     * UpdateSettingsUseCase with a correctly modified NotepadSettings object.
     */
    @Test
    fun `onFontSizeChange should invoke update use case with new font size`() = runTest {
        // Arrange: Define the new font size.
        val newSize = 20.sp

        // Act: Call the event handler on the ViewModel.
        viewModel.onFontSizeChange(newSize)

        // Assert: Verify that the updateSettingsUseCase was called exactly once
        // with a NotepadSettings object that has the updated font size.
        val expectedSettings = initialSettings.copy(fontSize = newSize)
        verify(updateSettingsUseCase).invoke(expectedSettings)
    }

    /**
     * Verifies that when `onFontFamilyChange` is called, the ViewModel invokes the
     * UpdateSettingsUseCase with a correctly modified NotepadSettings object.
     */
    @Test
    fun `onFontFamilyChange should invoke update use case with new font family`() = runTest {
        // Arrange: Define the new font family.
        val newFamily = FontFamily.SansSerif

        // Act: Call the event handler on the ViewModel.
        viewModel.onFontFamilyChange(newFamily)

        // Assert: Verify the updateSettingsUseCase was called with the correct data.
        val expectedSettings = initialSettings.copy(fontFamily = newFamily)
        verify(updateSettingsUseCase).invoke(expectedSettings)
    }

    /**
     * Verifies that when `onThemeChange` is called, the ViewModel invokes the
     * UpdateSettingsUseCase with a correctly modified NotepadSettings object.
     */
    @Test
    fun `onThemeChange should invoke update use case with new theme`() = runTest {
        // Arrange: Define the new theme.
        val newTheme = AppTheme.DARK

        // Act: Call the event handler on the ViewModel.
        viewModel.onThemeChange(newTheme)

        // Assert: Verify the updateSettingsUseCase was called with the correct data.
        val expectedSettings = initialSettings.copy(theme = newTheme)
        verify(updateSettingsUseCase).invoke(expectedSettings)
    }
}