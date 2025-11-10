package com.damm.files.ui

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.content.FileProvider
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.damm.files.R
import java.io.File
import java.text.SimpleDateFormat

val Context.favoritesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "file_manager_favorites"
)

internal fun formatSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024
    if (kb < 1024) return "$kb KB"
    val mb = kb / 1024
    if (mb < 1024) return "$mb MB"
    val gb = mb / 1024
    return "$gb GB"
}

internal fun canOpenInternally(extension: String): Boolean {
    return extension in listOf("txt", "md", "json", "xml", "png", "jpg", "jpeg")
}

internal fun isTextEditable(extension: String): Boolean {
    return extension in listOf("txt", "md", "json", "xml")
}

internal fun openWithExternalApp(context: Context, filePath: String) {
    try {
        val file = File(filePath)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider", // Be aware to declare this in the Manifest
            file
        )

        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, context.contentResolver.getType(uri))
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        context.startActivity(Intent.createChooser(intent, context.getString(R.string.open_with)))
    } catch (e: Exception) {
        // Handle error (ej. No app to open it)
        e.printStackTrace()
    }
}

@Composable
internal fun rememberMyFormatter(): SimpleDateFormat {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", locale)
    }
}