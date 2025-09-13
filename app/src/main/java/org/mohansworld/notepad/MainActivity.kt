package org.mohansworld.notepad

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.mohansworld.notepad.application.AppContainer
import org.mohansworld.notepad.domain.AppTheme
import org.mohansworld.notepad.ui.about.AboutScreen
import org.mohansworld.notepad.ui.editor.NotepadScreen
import org.mohansworld.notepad.ui.navigation.Screen
import org.mohansworld.notepad.ui.settings.SettingsScreen
import org.mohansworld.notepad.ui.settings.SettingsViewModel
import org.mohansworld.notepad.ui.theme.NotepadTheme
import org.mohansworld.notepad.ui.util.ViewModelFactory

/**
 * The main and only activity for the Notepad application.
 *
 * This activity serves as the entry point and host for the entire Jetpack Compose UI.
 * Its primary responsibilities are:
 * 1. Initializing the dependency container ([AppContainer]).
 * 2. Setting up the edge-to-edge display.
 * 3. Calling the root composable (`NotepadAppUI`) to build the user interface.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable the app to draw behind the system bars for a modern, immersive look.
        enableEdgeToEdge()

        // Retrieve the singleton AppContainer instance from the Application class.
        val appContainer = (application as NotepadApp).container

        setContent {
            // Delegate the entire UI composition to a dedicated root composable.
            NotepadAppUI(appContainer = appContainer, application = application)
        }
    }
}

/**
 * The root Composable function for the application.
 *
 * This function is responsible for setting up the theme, creating top-level ViewModels,
 * and initializing the navigation graph.
 *
 * @param appContainer The application's dependency container.
 */
@Composable
private fun NotepadAppUI(appContainer: AppContainer, application: Application) {
    val viewModelFactory = remember(appContainer, application) { ViewModelFactory(appContainer, application) }

    val settingsViewModel: SettingsViewModel = viewModel(factory = viewModelFactory)
    val settingsState by settingsViewModel.settings.collectAsState()

    val useDarkTheme = when (settingsState.theme) {
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    NotepadTheme(darkTheme = useDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            AppNavigationGraph(
                navController = navController,
                viewModelFactory = viewModelFactory,
                settingsViewModel = settingsViewModel
            )
        }
    }
}

/**
 * Defines the navigation graph for the application.
 *
 * This Composable centralizes all navigation logic, declaring each screen (destination)
 * and the Composables that should be displayed for each route.
 *
 * @param navController The controller that manages navigation between screens.
 * @param viewModelFactory The factory used to create ViewModels that are scoped to a specific screen.
 * @param settingsViewModel The app-level ViewModel for settings, passed down to the SettingsScreen.
 */
@Composable
private fun AppNavigationGraph(
    navController: NavHostController,
    viewModelFactory: ViewModelFactory,
    settingsViewModel: SettingsViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.NotepadEditor.route
    ) {
        // The main editor screen destination.
        composable(Screen.NotepadEditor.route) {
            NotepadScreen(
                viewModelFactory = viewModelFactory,
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToAbout = {
                    navController.navigate(Screen.About.route)
                }
            )
        }

        // The settings screen destination.
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // The about screen destination.
        composable(Screen.About.route) {
            AboutScreen(
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
