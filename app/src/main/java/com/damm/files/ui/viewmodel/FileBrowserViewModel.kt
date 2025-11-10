package com.damm.files.ui.viewmodel

import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.damm.files.data.repository.FileRepository
import com.damm.files.domain.FileItem
import com.damm.files.ui.data.BreadcrumbItem
import com.damm.files.ui.state.FileBrowserUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class FileBrowserViewModel(
    private val fileRepository: FileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FileBrowserUiState(isLoading = true))
    val uiState: StateFlow<FileBrowserUiState> = _uiState.asStateFlow()

    // Flujo para la ruta actual
    private val currentPathFlow = MutableStateFlow(Environment.getExternalStorageDirectory().absolutePath)

    // --- SOLUCIÓN AL BUG DE RECARGA ---
    // Gatillo para forzar la recarga de archivos
    private val refreshTrigger = MutableStateFlow(0) // CAMBIO: Unit -> 0

    // Flujo que reacciona a los cambios de ruta O al gatillo de refresco
    @OptIn(ExperimentalCoroutinesApi::class)
    private val filesFlow = combine(
        currentPathFlow,
        refreshTrigger
    ) { path, _ ->
        path // Solo nos importa la ruta
    }.flatMapLatest { path ->
        // Cada vez que la ruta (o el gatillo) cambia, obtenemos el nuevo flujo de archivos
        fileRepository.getFiles(path)
            .catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
                emit(emptyList()) // Emitir lista vacía en error
            }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Flujos separados para favoritos y recientes que NO disparan recarga de archivos
    private val favoritesFlow = fileRepository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptySet())

    private val recentsFlow = fileRepository.getRecentFiles()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    init {
        // Combinamos TODOS los flujos para construir la UI final
        viewModelScope.launch {
            combine(
                currentPathFlow,
                filesFlow,
                favoritesFlow,
                recentsFlow
            ) { path, files, favorites, recents ->
                FileBrowserUiState(
                    currentPath = path,
                    files = files,
                    isLoading = false, // La carga se maneja en el estado inicial
                    breadcrumbs = generateBreadcrumbs(path),
                    favorites = favorites,
                    recents = recents,
                    error = null // Limpiar error en éxito
                )
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }.collect {
                _uiState.value = it
            }
        }
    }

    fun navigateTo(path: String) {
        _uiState.update { it.copy(isLoading = true) }
        currentPathFlow.value = path
    }

    fun onFileClicked(file: FileItem) {
        if (file.isDirectory) {
            navigateTo(file.path)
        } else {
            // Añadir a recientes (esto ya no disparará una recarga de archivos)
            viewModelScope.launch {
                fileRepository.addRecentFile(file)
            }
        }
    }

    fun onBreadcrumbClicked(path: String) {
        navigateTo(path)
    }

    private fun generateBreadcrumbs(path: String): List<BreadcrumbItem> {
// ... (código generateBreadcrumbs existente sin cambios) ...
        val rootPath = Environment.getExternalStorageDirectory().absolutePath
        if (path == rootPath) {
            return listOf(BreadcrumbItem("Inicio", rootPath))
        }

        val breadcrumbs = mutableListOf<BreadcrumbItem>()
        breadcrumbs.add(BreadcrumbItem("Inicio", rootPath))

        val relativePath = path.removePrefix(rootPath)
        val segments = relativePath.split(File.separator).filter { it.isNotEmpty() }

        var accumulatingPath = rootPath
        segments.forEach { segment ->
            accumulatingPath += File.separator + segment
            breadcrumbs.add(BreadcrumbItem(segment, accumulatingPath))
        }

        return breadcrumbs
    }

    // --- Funciones de operaciones CUD (Actualizadas) ---

    fun addFavorite(file: FileItem) {
        viewModelScope.launch {
            fileRepository.addFavorite(file.path)
            // No se necesita refrescar, favoritesFlow lo maneja
        }
    }

    fun removeFavorite(file: FileItem) {
        viewModelScope.launch {
            fileRepository.removeFavorite(file.path)
            // No se necesita refrescar, favoritesFlow lo maneja
        }
    }

    fun deleteFile(file: FileItem) {
        viewModelScope.launch {
            if (fileRepository.deleteFile(file.path)) {
                // --- SOLUCIÓN AL BUG DE REFRESCO ---
                refreshTrigger.update { it + 1 } // CAMBIO: Unit -> it + 1
            } else {
                _uiState.update { it.copy(error = "No se pudo eliminar ${file.name}") }
            }
        }
    }

    fun renameFile(file: FileItem, newName: String) {
        viewModelScope.launch {
            if (fileRepository.renameFile(file.path, newName)) {
                // --- SOLUCIÓN AL BUG DE REFRESCO ---
                refreshTrigger.update { it + 1 } // CAMBIO: Unit -> it + 1
            } else {
                _uiState.update { it.copy(error = "No se pudo renombrar ${file.name}") }
            }
        }
    }

    // --- NUEVA FUNCIÓN ---
    fun createFile(filename: String) {
        viewModelScope.launch {
            val path = currentPathFlow.value
            if (fileRepository.createFile(path, filename)) {
                refreshTrigger.update { it + 1 } // CAMBIO: Unit -> it + 1
            } else {
                _uiState.update { it.copy(error = "No se pudo crear $filename") }
            }
        }
    }
}