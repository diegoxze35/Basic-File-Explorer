package com.damm.files.ui.composable

import android.os.Environment
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.damm.files.R
import com.damm.files.domain.FileItem
import com.damm.files.ui.canOpenInternally
import com.damm.files.ui.composable.dialog.CreateFileDialog
import com.damm.files.ui.composable.dialog.DeleteDialog
import com.damm.files.ui.composable.dialog.RenameDialog
import com.damm.files.ui.data.BreadcrumbItem
import com.damm.files.ui.data.TopAppBarState
import com.damm.files.ui.formatSize
import com.damm.files.ui.isTextEditable
import com.damm.files.ui.openWithExternalApp
import com.damm.files.ui.rememberMyFormatter
import com.damm.files.ui.viewmodel.FileBrowserViewModel
import java.io.File
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileBrowserScreen(
    viewModel: FileBrowserViewModel,
    onNavigateToViewer: (path: String) -> Unit,
    onNavigateToEditor: (path: String) -> Unit,
    onConfigureTopAppBar: (TopAppBarState) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var fileToRename by remember { mutableStateOf<FileItem?>(null) }
    var fileToDelete by remember { mutableStateOf<FileItem?>(null) }
    var showCreateFileDialog by remember { mutableStateOf(false) }

    val rootPath = Environment.getExternalStorageDirectory().absolutePath
    BackHandler(enabled = uiState.currentPath != rootPath) {
        val parentPath = File(uiState.currentPath).parentFile?.absolutePath ?: rootPath
        viewModel.navigateTo(parentPath)
    }

    onConfigureTopAppBar(
        TopAppBarState(
            isVisible = true,
            title = { Text(stringResource(R.string.app_name)) },
            actions = {
                Breadcrumbs(
                    items = uiState.breadcrumbs,
                    onItemClick = { viewModel.onBreadcrumbClicked(it.path) }
                )
            }
        )
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateFileDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.create_file))
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding) // Aplicar padding
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier
                .fillMaxSize()
                .padding(padding)) { // Aplicar padding
                items(uiState.files) { file ->
                    val isFavorite = uiState.favorites.contains(file.path)
                    FileItemRow(
                        file = file,
                        isFavorite = isFavorite,
                        onItemClick = {
                            if (file.isDirectory) {
                                viewModel.onFileClicked(file)
                            } else {
                                viewModel.onFileClicked(file) // Para recientes
                                when {
                                    isTextEditable(file.extension) -> onNavigateToEditor(file.path)
                                    canOpenInternally(file.extension) -> onNavigateToViewer(file.path)
                                    else -> openWithExternalApp(context, file.path)
                                }
                            }
                        },
                        onToggleFavorite = {
                            if (isFavorite) {
                                viewModel.removeFavorite(file)
                            } else {
                                viewModel.addFavorite(file)
                            }
                        },
                        onRenameClick = {
                            fileToRename = file
                        },
                        onDeleteClick = {
                            fileToDelete = file
                        }
                    )
                }
            }
        }
    }

    fileToRename?.let {
        RenameDialog(
            file = it,
            onDismiss = { fileToRename = null },
            onConfirm = { newName ->
                viewModel.renameFile(it, newName)
                fileToRename = null
            }
        )
    }

    fileToDelete?.let {
        DeleteDialog(
            file = it,
            onDismiss = { fileToDelete = null },
            onConfirm = {
                viewModel.deleteFile(it)
                fileToDelete = null
            }
        )
    }

    // --- NUEVO DIÁLOGO ---
    if (showCreateFileDialog) {
        CreateFileDialog(
            onDismiss = { showCreateFileDialog = false },
            onConfirm = { newName ->
                viewModel.createFile(newName)
                showCreateFileDialog = false
            }
        )
    }
}

@Composable
private fun FileItemRow(
    file: FileItem,
    isFavorite: Boolean,
    onItemClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val dateFormatter = rememberMyFormatter()
    ListItem(
        modifier = Modifier.combinedClickable(
            onClick = onItemClick,
            onLongClick = { menuExpanded = true }
        ),
        headlineContent = { Text(file.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = {
            Text(
                "${if (file.isDirectory) stringResource(R.string.directory) else formatSize(file.sizeInBytes)} - ${
                    dateFormatter.format(
                        Date(file.lastModified)
                    )
                }",
                style = MaterialTheme.typography.bodySmall
            )
        },
        leadingContent = {
            Icon(
                imageVector = if (file.isDirectory)
                    Icons.Default.Folder
                else
                    Icons.AutoMirrored.Filled.InsertDriveFile,
                contentDescription = null
            )
        },
        trailingContent = {
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = stringResource(R.string.favourite),
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.rename)) },
                            onClick = {
                                onRenameClick()
                                menuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete)) },
                            onClick = {
                                onDeleteClick()
                                menuExpanded = false
                            }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun Breadcrumbs(
    items: List<BreadcrumbItem>,
    onItemClick: (BreadcrumbItem) -> Unit
) {
    LazyRow(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
        items(items) { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onItemClick(item) }) {
                    Text(item.name)
                }
                if (item != items.last()) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}