package org.mohansworld.notepad.domain

import android.net.Uri

/**
 * Defines the contract for all file-related data operations in the application.
 *
 * This interface is part of the domain layer and abstracts the specific implementation
 * of file handling (e.g., using Android's ContentResolver, local files, or a remote server)
 * from the business logic (Use Cases). This adheres to the Dependency Inversion Principle,
 * making the system more modular, testable, and maintainable.
 *
 * Implementations of this interface reside in the `infrastructure` layer.
 */
interface FileRepository {

    /**
     * Opens a file from the given URI and reads its content into a string.
     *
     * As this is a potentially long-running I/O operation, it is a suspend function
     * and should be called from a coroutine.
     *
     * @param uri The URI of the file to open, typically obtained from a system file picker.
     * @return A [Result] object containing the file content as a [String] on success,
     *         or an [Exception] on failure (e.g., file not found, permission denied).
     */
    suspend fun openFile(uri: Uri): Result<String>

    /**
     * Saves the provided string content to a file at the given URI.
     *
     * As this is a potentially long-running I/O operation, it is a suspend function
     * and should be called from a coroutine.
     *
     * @param uri The URI of the file to save to, typically obtained from a system file picker.
     * @param content The string content to be written to the file.
     * @return A [Result] object containing [Unit] on success, or an [Exception] on failure
     *         (e.g., permission denied, storage full).
     */
    suspend fun saveFile(uri: Uri, content: String): Result<Unit>
}