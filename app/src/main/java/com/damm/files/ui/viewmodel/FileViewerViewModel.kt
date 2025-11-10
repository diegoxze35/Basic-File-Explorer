package com.damm.files.ui.viewmodel

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.damm.files.ui.data.FileType
import com.damm.files.ui.state.FileViewerUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class FileViewerViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(FileViewerUiState())
    val uiState: StateFlow<FileViewerUiState> = _uiState.asStateFlow()

    init {
        val encodedPath = savedStateHandle.get<String>("filePath") ?: ""
        val path = java.net.URLDecoder.decode(encodedPath, "UTF-8")
        if (path.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "Ruta de archivo inválida") }
        } else {
            loadFile(path)
        }
    }

    private fun loadFile(path: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, fileName = File(path).name) }

            withContext(Dispatchers.IO) {
                try {
                    val file = File(path)
                    val extension = file.extension.lowercase()

                    when (extension) {
                        "txt", "md" -> {
                            val content = file.readText()
                            _uiState.update { it.copy(
                                isLoading = false,
                                fileType = FileType.TEXT,
                                textContent = content
                            )}
                        }
                        "json" -> {
                            val content = file.readText()
                            _uiState.update { it.copy(
                                isLoading = false,
                                fileType = FileType.JSON,
                                textContent = content
                            )}
                        }
                        "xml" -> {
                            val content = file.readText()
                            _uiState.update { it.copy(
                                isLoading = false,
                                fileType = FileType.XML,
                                textContent = content
                            )}
                        }
                        "png", "jpg", "jpeg", "bmp", "webp" -> {
                            val bitmap = BitmapFactory.decodeFile(path)?.asImageBitmap()
                            if (bitmap != null) {
                                _uiState.update { it.copy(
                                    isLoading = false,
                                    fileType = FileType.IMAGE,
                                    imageBitmap = bitmap
                                )}
                            } else {
                                throw Exception("No se pudo decodificar la imagen")
                            }
                        }
                        else -> {
                            _uiState.update { it.copy(
                                isLoading = false,
                                fileType = FileType.UNSUPPORTED
                            )}
                        }
                    }

                } catch (e: OutOfMemoryError) {
                    _uiState.update { it.copy(isLoading = false, error = "El archivo es demasiado grande para abrir. ${e.message}") }
                } catch (e: Exception) {
                    e.printStackTrace()
                    _uiState.update { it.copy(isLoading = false, error = "Error al leer el archivo: ${e.message}") }
                }
            }
        }
    }
}
