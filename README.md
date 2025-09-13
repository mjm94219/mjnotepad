# MJ-Notepad

MJ-Notepad is a modern, professional-grade Notepad / Text Editor application for Android, built entirely with Jetpack Compose. It follows the principles of Clean Architecture to ensure a scalable, maintainable, and testable codebase.

## ✨ Features

- **Modern UI**: A clean and intuitive user interface built with Material 3 and Jetpack Compose.
- **Full Text Editor Functionality**:
    - Create, Open, and Save plain text files.
    - Standard editing actions: Cut, Copy, Paste, Select Word, and Select All.
- **Customization**:
    - **Font Size**: Adjust the editor's font size for better readability.
    - **Font Family**: Choose between Monospace (default), Sans Serif, and Serif.
    - **App Theme**: Switch between Light, Dark, and System Default themes.
- **Clean Architecture**: A robust architecture that separates concerns into distinct layers:
    - **Presentation**: Jetpack Compose UI and ViewModels.
    - **Domain**: Core business logic, use cases, and repository interfaces.
    - **Infrastructure**: Implementation of repositories, handling data from files and SharedPreferences.
- **State-of-the-Art Tooling**:
    - Built with the latest Android Gradle Plugin and Kotlin.
    - Leverages `libs.versions.toml` for streamlined dependency management.
- **Comprehensive Testing**:
    - Unit tests for ViewModels using JUnit and Mockito.
    - UI tests for Composables.

## 🏗️ Architecture

The application is structured into four main layers, following Clean Architecture principles:

-   `application`: Initializes the app and handles dependency injection using a simple service locator pattern (`AppContainer`).
-   `domain`: Contains the core application logic and entities. This layer is independent of the Android framework. It defines the "what" (e.g., `FileRepository` interface, `SaveFileUseCase`).
-   `infrastructure`: Implements the interfaces defined in the domain layer. It handles the "how" (e.g., `FileRepositoryImpl` using Android's `ContentResolver`, `SettingsRepositoryImpl` using `SharedPreferences`).
-   `presentation (ui)`: The user interface layer, built with Jetpack Compose. It includes screens, ViewModels, and navigation. ViewModels interact with the domain layer via Use Cases.

This separation ensures that business logic is isolated from UI and data source details, making the app easier to test and maintain.

## 🚀 Building and Running

### Prerequisites

-   Android Studio (latest stable version recommended, e.g., Koala or newer).
-   Android SDK targeting API 35+.

### Steps

1.  **Clone the repository:**
    ```sh
    git clone <repository-url>
    ```
2.  **Open in Android Studio:**
    - Open Android Studio.
    - Select `File > Open...` and navigate to the cloned `mjnotepad` directory.
3.  **Sync Gradle:**
    - Android Studio will automatically sync the Gradle project. This may take a few moments.
4.  **Run the application:**
    - Select the `app` configuration.
    - Choose a target device (emulator or physical device).
    - Click the 'Run' button (▶️).

## 🧪 Running Tests

### Unit Tests

To run the unit tests, which validate the logic in the ViewModels:

1.  Navigate to `app/src/test/java/org/mohansworld/notepad`.
2.  Right-click on a test file (e.g., `NotepadViewModelTest.kt`) and select 'Run'.

### UI (Instrumentation) Tests

To run the UI tests, which verify the behavior of the Composable screens:

1.  Navigate to `app/src/androidTest/java/org/mohansworld/notepad`.
2.  Right-click on a test file (e.g., `NotepadScreenTest.kt`) and select 'Run'.
3.  Ensure an emulator or physical device is connected.

---

This project serves as a comprehensive example of building a production-quality Android app using modern development practices.