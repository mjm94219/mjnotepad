package org.mohansworld.notepad.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * A JUnit 4 that swaps the main coroutine dispatcher with a [TestDispatcher] for unit tests.
 *
 * In a standard Android app, `Dispatchers.Main` is tied to the Android UI thread (the "Looper").
 * Unit tests run on a local JVM, not an Android device, so this dispatcher is not available.
 * Attempting to call code that uses `Dispatchers.Main` (like `viewModelScope.launch`) in a
 * unit test will cause an exception.
 *
 * This rule solves that problem by intercepting the test execution and replacing the real
 * `Dispatchers.Main` with a provided `TestDispatcher` before the test runs. After the test
 * finishes, it cleans up by restoring the original main dispatcher.
 *
 * ### Usage
 *
 * ```
 * @ExperimentalCoroutinesApi
 * class MyViewModelTest {
 *
 *     @get:Rule
 *     val mainDispatcherRule = MainDispatcherRule()
 *
 *     // ... tests ...
 * }
 * ```
 *
 * @param testDispatcher The [TestDispatcher] to use as the main dispatcher. Defaults to
 *                       [UnconfinedTestDispatcher], which executes coroutines immediately
 *                       in a blocking way, making tests simple and predictable. For more
 *                       control over time, a [StandardTestDispatcher] can be provided.
 */
@ExperimentalCoroutinesApi
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    /**
     * Invoked by JUnit when a test is about to start.
     *
     * This is where we replace the real `Dispatchers.Main` with our `testDispatcher`.
     * From this point on, any coroutine launched on the main dispatcher within the test
     * will actually run on the provided test dispatcher.
     */
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    /**
     * Invoked by JUnit when a test has finished.
     *
     * This is where we clean up by resetting the main dispatcher to its original state.
     * This is crucial to ensure that tests do not interfere with each other.
     */
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}