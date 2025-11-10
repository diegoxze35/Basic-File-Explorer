package com.damm.files.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.damm.files.data.repository.FileRepository
import com.damm.files.ui.state.FileEditorUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.net.URLDecoder

class FileEditorViewModel(
    private val fileRepository: FileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(FileEditorUiState(isLoading = true))
    val uiState: StateFlow<FileEditorUiState> = _uiState.asStateFlow()
    private val _saveEvent = MutableSharedFlow<String>()
    val saveEvent: SharedFlow<String> = _saveEvent.asSharedFlow()

    private val filePath: String

    init {
        val encodedPath = savedStateHandle.get<String>("filePath") ?: ""
        filePath = URLDecoder.decode(encodedPath, "UTF-8")

        if (filePath.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "Ruta de archivo inválida") }
        } else {
            loadFile()
        }
    }

    private fun loadFile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, fileName = File(filePath).name) }
            try {
                val content = fileRepository.readFileContent(filePath)
                _uiState.update {
                    it.copy(isLoading = false, content = content)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "No se pudo leer el archivo: ${e.message}")
                }
            }
        }
    }

    fun saveFile(content: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val success = fileRepository.saveFileContent(filePath, content)
            if (success) {
                _saveEvent.emit("¡Guardado exitosamente!")
            } else {
                _saveEvent.emit("Error: No se pudo guardar el archivo")
            }
            _uiState.update { it.copy(isSaving = false) }
        }
    }
}