package com.damm.files.ui.state

import androidx.compose.ui.graphics.ImageBitmap
import com.damm.files.ui.data.FileType

data class FileViewerUiState(
    val isLoading: Boolean = true,
    val fileName: String = "",
    val fileType: FileType = FileType.UNSUPPORTED,
    val textContent: String? = null,
    val imageBitmap: ImageBitmap? = null,
    val error: String? = null
)
