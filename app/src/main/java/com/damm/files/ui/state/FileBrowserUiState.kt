package com.damm.files.ui.state

import android.os.Environment
import com.damm.files.domain.FileItem
import com.damm.files.ui.data.BreadcrumbItem

data class FileBrowserUiState(
    val currentPath: String = Environment.getExternalStorageDirectory().absolutePath,
    val files: List<FileItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val breadcrumbs: List<BreadcrumbItem> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val recents: List<FileItem> = emptyList()
)
