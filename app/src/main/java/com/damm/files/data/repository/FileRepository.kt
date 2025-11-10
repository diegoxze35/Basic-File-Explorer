package com.damm.files.data.repository

import com.damm.files.domain.FileItem
import kotlinx.coroutines.flow.Flow

interface FileRepository {
    fun getFiles(path: String): Flow<List<FileItem>>
    suspend fun copyFile(sourcePath: String, destPath: String): Boolean
    suspend fun moveFile(sourcePath: String, destPath: String): Boolean
    suspend fun renameFile(path: String, newName: String): Boolean
    suspend fun deleteFile(path: String): Boolean

    suspend fun createFile(path: String, filename: String): Boolean
    suspend fun readFileContent(path: String): String
    suspend fun saveFileContent(path: String, content: String): Boolean

    // Fav (DataStore)
    fun getFavorites(): Flow<Set<String>>
    suspend fun addFavorite(path: String)
    suspend fun removeFavorite(path: String)

    // Recents (Room)
    fun getRecentFiles(): Flow<List<FileItem>>
    suspend fun addRecentFile(file: FileItem)
}