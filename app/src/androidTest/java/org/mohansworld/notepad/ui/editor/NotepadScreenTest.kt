package org.mohansworld.notepad.ui.editor

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mohansworld.notepad.R
import org.mohansworld.notepad.application.AppContainer
import org.mohansworld.notepad.domain.GetSettingsUseCase
import org.mohansworld.notepad.domain.NotepadSettings
import org.mohansworld.notepad.domain.OpenFileUseCase
import org.mohansworld.notepad.domain.SaveFileUseCase
import org.mohansworld.notepad.ui.theme.NotepadTheme
import org.mohansworld.notepad.ui.util.ViewModelFactory

/**
 * UI tests for the [NotepadScreen] Composable.
 *
 * This test class verifies that the UI components of the NotepadScreen are displayed correctly
 * and respond to user interactions as expected. It uses Mockito to provide fake dependencies
 * (Use Cases), isolating the UI layer for testing.
 *
 * Note: This is an instrumentation test and must be located in the `androidTest` source set.
 */
class NotepadScreenTest {

    /**
     * The AndroidComposeTestRule provides a testing environment for Jetpack Compose UIs
     * running in an Android environment. It launches an Activity and allows access to its
     * context and resources, which is necessary for fetching string resources.
     */
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // Mocks for the dependencies required by the ViewModel.
    private lateinit var mockAppContainer: AppContainer
    private lateinit var mockGetSettingsUseCase: GetSettingsUseCase
    private lateinit var mockOpenFileUseCase: OpenFileUseCase
    private lateinit var mockSaveFileUseCase: SaveFileUseCase

    /**
     * Sets up the testing environment before each test.
     * This function initializes all the mock dependencies. This is the "Arrange" phase for our tests.
     */
    @Before
    fun setUp() {
        // Use the idiomatic `mock()` from mockito-kotlin.
        mockGetSettingsUseCase = mock()
        mockOpenFileUseCase = mock()
        mockSaveFileUseCase = mock()
        mockAppContainer = mock()

        // Configure the mock AppContainer to return our mock Use Cases.
        // This simulates the app's dependency injection setup.
        whenever(mockAppContainer.getSettingsUseCase).thenReturn(mockGetSettingsUseCase)
        whenever(mockAppContainer.openFileUseCase).thenReturn(mockOpenFileUseCase)
        whenever(mockAppContainer.saveFileUseCase).thenReturn(mockSaveFileUseCase)

        // The NotepadViewModel requires a flow of settings. We provide a default, empty one.
        whenever(mockGetSettingsUseCase.invoke()).thenReturn(flowOf(NotepadSettings()))
    }

    /**
     * Tests that the TopAppBar and its title and menu icon are displayed when the screen is launched.
     */
    @Test
    fun topAppBarIsDisplayed_whenScreenLaunches() {
        // Arrange: Launch the screen.
        launchNotepadScreen()

        // Assert: Verify that the expected UI elements are present.
        // Best Practice: Use string resources instead of hardcoded strings.
        // This line now works because composeTestRule provides an 'activity'.
        val appName = composeTestRule.activity.getString(R.string.app_name)
        val menuContentDesc = composeTestRule.activity.getString(R.string.menu)

        composeTestRule.onNodeWithText(appName).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(menuContentDesc).assertIsDisplayed()
    }

    /**
     * Tests that clicking the menu icon in the TopAppBar correctly displays the DropdownMenu items.
     */
    @Test
    fun dropdownMenuIsDisplayed_whenMenuIsClicked() {
        // Arrange: Launch the screen.
        launchNotepadScreen()
        val menuContentDesc = composeTestRule.activity.getString(R.string.menu)

        // Act: Perform a click on the menu icon.
        composeTestRule.onNodeWithContentDescription(menuContentDesc).performClick()

        // Assert: Verify that the menu items are now visible.
        val newText = composeTestRule.activity.getString(R.string.file_new)
        val openText = composeTestRule.activity.getString(R.string.file_open)
        val saveText = composeTestRule.activity.getString(R.string.file_save)
        val settingsText = composeTestRule.activity.getString(R.string.settings)

        composeTestRule.onNodeWithText(newText).assertIsDisplayed()
        composeTestRule.onNodeWithText(openText).assertIsDisplayed()
        composeTestRule.onNodeWithText(saveText).assertIsDisplayed()
        composeTestRule.onNodeWithText(settingsText).assertIsDisplayed()
    }

    /**
     * A private helper function to reduce boilerplate by setting the Compose content for each test.
     * This centralizes the setup of the UI under test.
     */
    private fun launchNotepadScreen() {
        composeTestRule.setContent {
            NotepadTheme {
                NotepadScreen(
                    viewModelFactory = ViewModelFactory(mockAppContainer, composeTestRule.activity.application),
                    onNavigateToSettings = { /* No-op for this test */ },
                    onNavigateToAbout = { /* No-op for this test */ }
                )
            }
        }
    }

}