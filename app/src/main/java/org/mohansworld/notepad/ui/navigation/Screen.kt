package org.mohansworld.notepad.ui.navigation

/**
 * A sealed class that defines all possible navigation destinations within the application.
 *
 * Using a sealed class for navigation routes provides several key advantages:
 * 1.  **Type Safety:** It prevents typos that can occur when using raw strings for routes.
 *     The compiler will catch any mistakes if a route name is changed.
 * 2.  **Centralization:** All available screens are defined in a single, authoritative location,
 *     making the navigation graph easy to understand and maintain.
 * 3.  **Scalability:** It allows for defining complex routes with arguments in a structured way
 *     (though not needed in this simple app).
 *
 * Each object inside this class represents a unique screen.
 *
 * @property route The unique string identifier used by the Jetpack Navigation library to
 *                 identify this destination.
 */
sealed class Screen(val route: String) {
    /**
     * Represents the main text editor screen.
     * This is the start destination of the application.
     */
    data object NotepadEditor : Screen("editor")

    /**
     * Represents the screen where users can configure application settings.
     */
    data object Settings : Screen("settings")

    /**
     * Represents the "About" screen, where users can view information
     * about the application such as version, author, and license.
     */
    data object About : Screen("about")
}
