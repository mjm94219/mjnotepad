package org.mohansworld.notepad.domain

import android.net.Uri

/**
 * Encapsulates the business logic for opening a file and reading its content.
 *
 * This Use Case (or Interactor) acts as a bridge between the presentation layer (ViewModel)
 * and the data layer (Repository). It ensures that the ViewModel doesn't need to know
 * *how* a file is opened, only that it *can* be opened.
 *
 * The use of the `operator fun invoke` allows an instance of this class to be called as if it
 * were a function, for example: `openFileUseCase(fileUri)`.
 *
 * @param fileRepository The repository that provides the concrete implementation for file access.
 *                       This Use Case depends on the [FileRepository] abstraction.
 */
class OpenFileUseCase(private val fileRepository: FileRepository) {

    /**
     * Executes the use case to open a file from a specific URI.
     *
     * As this is a potentially long-running I/O operation, it is a `suspend` function.
     *
     * @param uri The URI of the file to be opened.
     * @return A [Result] object that encapsulates the outcome:
     *         - On success, it contains the file's content as a [String].
     *         - On failure, it contains the [Exception] that occurred.
     */
    suspend operator fun invoke(uri: Uri): Result<String> = fileRepository.openFile(uri)
}