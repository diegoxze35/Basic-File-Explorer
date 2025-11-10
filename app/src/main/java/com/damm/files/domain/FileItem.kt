package com.damm.files.domain

data class FileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeInBytes: Long,
    val lastModified: Long,
    val extension: String
)
