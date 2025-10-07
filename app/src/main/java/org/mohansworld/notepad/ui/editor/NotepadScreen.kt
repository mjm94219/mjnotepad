package org.mohansworld.notepad.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import org.mohansworld.notepad.R
import org.mohansworld.notepad.ui.util.ViewModelFactory

/**
 * The main screen of the notepad application, providing a text editor interface.
 *
 * This Composable function is the stateful container for the editor UI. It observes the
 * [NotepadViewModel] for UI state, handles user interactions, and orchestrates actions like
 * file operations and navigation.
 *
 * @param viewModelFactory The factory for creating the [NotepadViewModel].
 * @param onNavigateToSettings Lambda invoked when navigating to Settings.
 * @param onNavigateToAbout Lambda invoked when navigating to About.
 * @param viewModel The [NotepadViewModel] instance scoped to this screen.
 */
@Composable
fun NotepadScreen(
    viewModelFactory: ViewModelFactory,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    viewModel: NotepadViewModel = viewModel(factory = viewModelFactory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    var showSaveDialog by remember { mutableStateOf(false) }

    // ADDED: State to hold the current, zoomable font size.
    var dynamicFontSize by remember { mutableStateOf(uiState.settings.fontSize) }

    // ADDED: This effect syncs our dynamic font size with the settings.
    LaunchedEffect(uiState.settings.fontSize) {
        dynamicFontSize = uiState.settings.fontSize
    }

    // Launchers for file operations
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.openFile(uri)
                showSaveDialog = false
            }
        }
    )

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
        onResult = { uri ->
            if (uri != null) {
                viewModel.saveFile(uri, uiState.textFieldValue.text)
                showSaveDialog = false
            }
        }
    )

    // Back press handling
    BackHandler(enabled = uiState.hasUnsavedChanges) {
        showSaveDialog = true
    }

    // Snackbar messages
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            scope.launch {
                snackbarHostState.showSnackbar(message)
                viewModel.onSnackbarShown()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            NotepadAppBar(
                title = uiState.currentFilePath ?: stringResource(R.string.app_name),
                onNew = {
                    if (uiState.hasUnsavedChanges) showSaveDialog = true
                    else viewModel.newFile()
                },
                onOpen = {
                    if (uiState.hasUnsavedChanges) {
                        showSaveDialog = true
                    } else {
                        openDocumentLauncher.launch(arrayOf("text/plain"))
                    }
                },
                onSave = {
                    if (uiState.currentFileUri != null) {
                        viewModel.saveFile(uiState.currentFileUri!!, uiState.textFieldValue.text)
                    } else {
                        createDocumentLauncher.launch("untitled.txt")
                    }
                },
                onSaveAs = { createDocumentLauncher.launch("untitled.txt") },
                onNavigateToSettings = onNavigateToSettings,
                onCopy = {
                    if (!uiState.textFieldValue.selection.collapsed) {
                        val selection = uiState.textFieldValue.selection
                        val selectedText = uiState.textFieldValue.text.substring(
                            selection.min,
                            selection.max
                        )
                        val clip = ClipData.newPlainText("Copied Text", selectedText)
                        clipboardManager.setPrimaryClip(clip)
                    }
                },
                onCut = {
                    if (!uiState.textFieldValue.selection.collapsed) {
                        val selection = uiState.textFieldValue.selection
                        val selectedText = uiState.textFieldValue.text.substring(
                            selection.min,
                            selection.max
                        )
                        val clip = ClipData.newPlainText("Cut Text", selectedText)
                        clipboardManager.setPrimaryClip(clip)
                        val newText = uiState.textFieldValue.text.replaceRange(
                            startIndex = selection.min,
                            endIndex = selection.max,
                            replacement = ""
                        )
                        val newSelection = TextRange(selection.min, selection.min)
                        viewModel.onTextChanged(
                            TextFieldValue(text = newText, selection = newSelection)
                        )
                    }
                },
                onPaste = {
                    val clipData = clipboardManager.primaryClip ?: return@NotepadAppBar
                    if (clipData.itemCount == 0) return@NotepadAppBar
                    val pastedText = clipData.getItemAt(0).text?.toString() ?: return@NotepadAppBar

                    val selection = uiState.textFieldValue.selection
                    val newText = uiState.textFieldValue.text.replaceRange(
                        startIndex = selection.min,
                        endIndex = selection.max,
                        replacement = pastedText
                    )
                    val newCursorPos = selection.min + pastedText.length
                    val newSelection = TextRange(newCursorPos, newCursorPos)
                    viewModel.onTextChanged(
                        TextFieldValue(text = newText, selection = newSelection)
                    )
                },
                onSelectWord = { viewModel.selectWord() },
                onSelectAll = { viewModel.selectAll() },
                onAbout = { onNavigateToAbout() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // MODIFIED: Wrapped the TextField in a Box to apply the gesture detector
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            val newSize = (dynamicFontSize.value * zoom)
                            // Coerce (clamp) the value to prevent it from becoming too small or large
                            dynamicFontSize = newSize.coerceIn(10f, 50f).sp
                        }
                    }
            ) {
                TextField(
                    value = uiState.textFieldValue,
                    onValueChange = { viewModel.onTextChanged(it) },
                    modifier = Modifier.fillMaxSize(),
                    textStyle = TextStyle(
                        fontFamily = uiState.settings.fontFamily,
                        fontSize = dynamicFontSize // MODIFIED: Use the dynamic font size state here
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
        }

        // Save Changes Dialog
        if (showSaveDialog) {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = { Text(stringResource(R.string.save_changes_title)) },
                text = { Text(stringResource(R.string.save_changes_message)) },
                confirmButton = {
                    TextButton(onClick = {
                        if (uiState.currentFileUri != null) {
                            viewModel.saveFile(uiState.currentFileUri!!, uiState.textFieldValue.text)
                        } else {
                            createDocumentLauncher.launch("untitled.txt")
                        }
                        showSaveDialog = false
                    }) {
                        Text(stringResource(R.string.save))
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            viewModel.newFile()
                            showSaveDialog = false
                        }) {
                            Text(stringResource(R.string.discard))
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = {
                            (context as? ComponentActivity)?.finishAndRemoveTask()
                        }) {
                            Text(stringResource(R.string.quit_without_saving))
                        }
                    }
                }
            )
        }
    }
}