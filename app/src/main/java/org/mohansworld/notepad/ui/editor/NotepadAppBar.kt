package org.mohansworld.notepad.ui.editor

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import org.mohansworld.notepad.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotepadAppBar(
    title: String,
    onNew: () -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onSaveAs: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onSelectWord: () -> Unit,
    onSelectAll: () -> Unit,
    onAbout: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(title) },
        actions = {
            IconButton(onClick = { showMenu = !showMenu }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.menu)
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.file_new)) },
                    onClick = { onNew(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.file_open)) },
                    onClick = { onOpen(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.file_save)) },
                    onClick = { onSave(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.file_save_as)) },
                    onClick = { onSaveAs(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.edit_cut)) },
                    onClick = { onCut(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.edit_copy)) },
                    onClick = { onCopy(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.edit_paste)) },
                    onClick = { onPaste(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.edit_select_word)) },
                    onClick = { onSelectWord(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.edit_select_all)) },
                    onClick = { onSelectAll(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.settings)) },
                    onClick = { onNavigateToSettings(); showMenu = false }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.about)) },
                    onClick = { onAbout(); showMenu = false }
                )
            }
        }
    )
}
