package com.damm.files.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.damm.files.data.database.dao.RecentsDao
import com.damm.files.data.database.entity.RecentFileEntity

@Database(
    entities = [RecentFileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RecentsDatabase : RoomDatabase() {
    abstract fun recentsDao(): RecentsDao
}