package org.mohansworld.notepad

import android.app.Application
import org.mohansworld.notepad.application.AppContainer

/**
 * The custom [Application] class for the MJ-Notepad application.
 *
 * This class serves as the global entry point and lifecycle owner for the entire application.
 * Its primary responsibility is to initialize and hold the singleton instance of the
 * [AppContainer], which manages all application-level dependencies.
 *
 * By creating the [AppContainer] here, we ensure that:
 * 1.  It is created only once when the application starts.
 * 2.  It has a lifecycle tied to the application itself, surviving configuration changes
 *     and activity recreation.
 * 3.  It can be easily accessed from any part of the app that has access to the
 *     application context (like Activities and ViewModels).
 *
 * Remember to declare this class in the `AndroidManifest.xml` file using the
 * `android:name=".NotepadApp"` attribute on the `<application>` tag.
 */
class NotepadApp : Application() {

    /**
     * The singleton dependency container for the entire application.
     *
     * It is initialized in [onCreate] and is accessible throughout the app's lifecycle.
     * The `lateinit` modifier indicates that it will be initialized before its first use.
     * The `private set` makes the property read-only from outside this class, preventing
     * other parts of the app from accidentally reassigning the container.
     */
    lateinit var container: AppContainer
        private set

    /**
     * Called when the application is starting, before any other components are created.
     * This is the ideal place to perform one-time initializations.
     */
    override fun onCreate() {
        super.onCreate()
        // Instantiate the AppContainer, passing the application context so it can create
        // dependencies that require a context (like data sources).
        container = AppContainer(this)
    }
}