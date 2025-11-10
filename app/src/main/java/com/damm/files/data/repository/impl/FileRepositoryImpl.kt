package com.damm.files.data.repository.impl

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.damm.files.data.database.dao.RecentsDao
import com.damm.files.data.database.toFileItem
import com.damm.files.data.database.toRecentFileEntity
import com.damm.files.data.repository.FileRepository
import com.damm.files.domain.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

private object PrefKeys {
    val FAVORITES_KEY = stringSetPreferencesKey("favorites_paths")
}

class FileRepositoryImpl(
    private val context: Context, // Podría ser útil para ContentResolver más adelante
    private val favoritesDataStore: DataStore<Preferences>,
    private val recentsDao: RecentsDao
) : FileRepository {

    override fun getFiles(path: String): Flow<List<FileItem>> = flow {
        try {
            val directory = File(path)
            if (!directory.exists() || !directory.canRead()) {
                // Manejar ruta inaccesible
                emit(emptyList<FileItem>())
                return@flow
            }

            val files = directory.listFiles() ?: emptyArray()

            val fileItems = files.map { file ->
                FileItem(
                    name = file.name,
                    path = file.absolutePath,
                    isDirectory = file.isDirectory,
                    sizeInBytes = if (file.isDirectory) 0 else file.length(),
                    lastModified = file.lastModified(),
                    extension = file.extension
                )
            }
            // Sort: carpetas primero, luego por nombre
            emit(fileItems.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() })))

        } catch (e: Exception) {
            // Manejar excepción de seguridad
            e.printStackTrace()
            emit(emptyList<FileItem>())
        }
    }.flowOn(Dispatchers.IO) // Siempre ejecutar I/O en el hilo de IO

    // --- Operaciones de Archivos ---

    override suspend fun copyFile(sourcePath: String, destPath: String): Boolean =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val source = File(sourcePath)
                val dest = File(destPath)
                if (source.isDirectory) {
                    source.copyRecursively(dest, overwrite = true)
                } else {
                    source.copyTo(dest, overwrite = true)
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    override suspend fun createFile(path: String, filename: String): Boolean =
        withContext(Dispatchers.IO) {
            return@withContext try {
                File(path, filename).createNewFile()
            } catch (e: IOException) {
                e.printStackTrace()
                false
            }
        }

    override suspend fun readFileContent(path: String): String = withContext(Dispatchers.IO) {
        return@withContext try {
            File(path).readText()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun saveFileContent(path: String, content: String): Boolean =
        withContext(Dispatchers.IO) {
            return@withContext try {
                File(path).writeText(content)
                true
            } catch (e: IOException) {
                e.printStackTrace()
                false
            }
        }

    override suspend fun moveFile(sourcePath: String, destPath: String): Boolean =
        withContext(Dispatchers.IO) {
            return@withContext try {
                // renameTo es la forma de mover archivos en el mismo FileSystem
                File(sourcePath).renameTo(File(destPath))
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    override suspend fun renameFile(path: String, newName: String): Boolean =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val file = File(path)
                val newFile = File(file.parent, newName)
                file.renameTo(newFile)
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    override suspend fun deleteFile(path: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val file = File(path)
            if (file.isDirectory) {
                file.deleteRecursively()
            } else {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- Favoritos (DataStore) ---

    override fun getFavorites(): Flow<Set<String>> {
        return favoritesDataStore.data.map { preferences ->
            preferences[PrefKeys.FAVORITES_KEY] ?: emptySet()
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun addFavorite(path: String) {
        withContext(Dispatchers.IO) {
            favoritesDataStore.edit { preferences ->
                val currentFavorites = preferences[PrefKeys.FAVORITES_KEY] ?: emptySet()
                preferences[PrefKeys.FAVORITES_KEY] = currentFavorites + path
            }
        }
    }

    override suspend fun removeFavorite(path: String) {
        withContext(Dispatchers.IO) {
            favoritesDataStore.edit { preferences ->
                val currentFavorites = preferences[PrefKeys.FAVORITES_KEY] ?: emptySet()
                preferences[PrefKeys.FAVORITES_KEY] = currentFavorites - path
            }
        }
    }

    // --- Recientes (Room) ---

    override fun getRecentFiles(): Flow<List<FileItem>> {
        return recentsDao.getRecentFiles().map { list ->
            list.map { it.toFileItem() }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun addRecentFile(file: FileItem) {
        withContext(Dispatchers.IO) {
            recentsDao.insertRecent(file.toRecentFileEntity())
        }
    }
}