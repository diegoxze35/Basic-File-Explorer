package com.damm.files.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_files")
data class RecentFileEntity(
    @PrimaryKey val path: String,
    val name: String,
    val sizeInBytes: Long,
    val lastModified: Long,
    val extension: String,
    val accessedTimestamp: Long = System.currentTimeMillis()
)
