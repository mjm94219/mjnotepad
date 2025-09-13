package org.mohansworld.notepad.infrastructure

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.mohansworld.notepad.domain.FileRepository
import java.io.BufferedReader
import java.io.FileOutputStream
import java.io.InputStreamReader

/**
 * An infrastructure-layer implementation of the [FileRepository] interface.
 *
 * This class is responsible for the concrete logic of reading from and writing to files
 * on the Android platform. It uses Android's ContentResolver to handle URIs provided
 * by the system's file picker, ensuring compatibility with the Storage Access Framework (SAF).
 *
 * All file I/O operations are performed on the [Dispatchers.IO] coroutine context to prevent
 * blocking the main thread, which is essential for a responsive UI.
 *
 * @param context The application context, needed to access the `contentResolver`.
 */
class FileRepositoryImpl(private val context: Context) : FileRepository {

    /**
     * Opens and reads the entire content of a file specified by a URI.
     *
     * This implementation uses a [BufferedReader] to efficiently read the file line by line.
     * The `use` block ensures that the underlying streams are automatically and safely closed,
     * even if an exception occurs.
     *
     * @param uri The URI of the file to read.
     * @return A [Result] containing the file's content as a single [String] on success,
     *         or an [Exception] on failure.
     */
    override suspend fun openFile(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Access the ContentResolver to handle the URI.
            val content = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                // Use a BufferedReader for efficient reading and readLines() for concise code.
                BufferedReader(InputStreamReader(inputStream)).readLines().joinToString("\n")
            } ?: "" // If the stream is null, return an empty string.

            Result.success(content)
        } catch (e: Exception) {
            // Wrap any exceptions (e.g., IOException, SecurityException) in a Result.failure.
            Result.failure(e)
        }
    }

    /**
     * Writes the given string content to a file specified by a URI.
     *
     * This implementation uses a [FileOutputStream] obtained from a ParcelFileDescriptor
     * to write the content. The `use` block ensures that the file descriptor and output stream
     * are automatically and safely closed.
     *
     * @param uri The URI of the file to write to.
     * @param content The string content to save.
     * @return A [Result] containing [Unit] on success, or an [Exception] on failure.
     */
    override suspend fun saveFile(uri: Uri, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Use the ContentResolver to get a writeable file descriptor for the URI.
            context.contentResolver.openFileDescriptor(uri, "w")?.use { pfd ->
                FileOutputStream(pfd.fileDescriptor).use { outputStream ->
                    // Write the content as a byte array.
                    outputStream.write(content.toByteArray())
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            // Wrap any exceptions in a Result.failure.
            Result.failure(e)
        }
    }
}