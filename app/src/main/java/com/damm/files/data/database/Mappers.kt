package com.damm.files.data.database

import com.damm.files.data.database.entity.RecentFileEntity
import com.damm.files.domain.FileItem

fun RecentFileEntity.toFileItem(): FileItem {
    return FileItem(
        name = this.name,
        path = this.path,
        isDirectory = false, // Los recientes son siempre archivos
        sizeInBytes = this.sizeInBytes,
        lastModified = this.lastModified,
        extension = this.extension
    )
}

fun FileItem.toRecentFileEntity(): RecentFileEntity {
    return RecentFileEntity(
        path = this.path,
        name = this.name,
        sizeInBytes = this.sizeInBytes,
        lastModified = this.lastModified,
        extension = this.extension,
        accessedTimestamp = System.currentTimeMillis()
    )
}
