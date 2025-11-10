package com.damm.files.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.damm.files.data.database.entity.RecentFileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentsDao {

    /**
     * Inserta un archivo reciente. Si ya existe, lo reemplaza
     * para actualizar el accessedTimestamp.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(file: RecentFileEntity)

    /**
     * Obtiene los 20 archivos más recientes.
     */
    @Query("SELECT * FROM recent_files ORDER BY accessedTimestamp DESC LIMIT 20")
    fun getRecentFiles(): Flow<List<RecentFileEntity>>

    /**
     * (Opcional) Limpia archivos que no se han accedido en mucho tiempo.
     */
    @Query("DELETE FROM recent_files WHERE accessedTimestamp < :timestamp")
    suspend fun clearOldRecents(timestamp: Long)
}