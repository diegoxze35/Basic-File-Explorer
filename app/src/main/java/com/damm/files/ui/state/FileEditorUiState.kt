package com.damm.files.ui.state

data class FileEditorUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val fileName: String = "",
    val content: String? = null,
    val error: String? = null
)
