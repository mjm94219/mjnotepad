package org.mohansworld.notepad.domain

import android.net.Uri

/**
 * Encapsulates the business logic for saving content to a file.
 *
 * As a Use Case (or Interactor) in Clean Architecture, this class provides a simple,
 * stable API for the presentation layer (ViewModel) to perform a save operation,
 * without needing to know the underlying implementation details.
 *
 * The `operator fun invoke` overload allows this class to be used like a function,
 * enhancing readability: `saveFileUseCase(uri, text)`.
 *
 * @param fileRepository The repository that handles the actual file I/O operations.
 *                       This use case depends on the [FileRepository] abstraction.
 */
class SaveFileUseCase(private val fileRepository: FileRepository) {

    /**
     * Executes the use case to save the given content to the specified URI.
     *
     * This is a `suspend` function because file I/O can be a long-running operation
     * that should not block the main thread.
     *
     * @param uri The destination URI where the file content will be saved.
     * @param content The string content to write to the file.
     * @return A [Result] that encapsulates the outcome:
     *         - On success, it contains [Unit].
     *         - On failure, it contains the [Exception] that occurred.
     */
    suspend operator fun invoke(uri: Uri, content: String): Result<Unit> =
        fileRepository.saveFile(uri, content)
}