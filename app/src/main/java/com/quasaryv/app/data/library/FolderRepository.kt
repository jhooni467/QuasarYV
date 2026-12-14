package com.quasaryv.app.data.library

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class FolderAccess(val uri: Uri, val name: String, val path: String)

/**
 * Carpetas autorizadas mediante el selector de carpetas del sistema (SAF).
 * La fuente de verdad son los permisos persistidos del sistema: no se guardan duplicados.
 */
class FolderRepository(private val context: Context) {

    private val _folders = MutableStateFlow(load())
    val folders: StateFlow<List<FolderAccess>> = _folders

    fun reload() {
        _folders.value = load()
    }

    fun add(uri: Uri): Boolean {
        return try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            reload()
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun remove(uri: Uri) {
        try {
            context.contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: Exception) {
            // Si el permiso ya no existe no hay nada que liberar.
        }
        reload()
    }

    private fun load(): List<FolderAccess> =
        context.contentResolver.persistedUriPermissions
            .filter { it.isReadPermission && DocumentsContract.isTreeUri(it.uri) }
            .map { describe(it.uri) }
            .sortedBy { it.name.lowercase() }

    private fun describe(uri: Uri): FolderAccess {
        val docId = try { DocumentsContract.getTreeDocumentId(uri) } catch (_: Exception) { "" }
        val volume = docId.substringBefore(':', "")
        val relative = docId.substringAfter(':', "")
        val volumeLabel = if (volume == "primary") "Almacenamiento interno" else "Almacenamiento externo"
        val path = if (relative.isBlank()) volumeLabel else "$volumeLabel/$relative"
        val name = DocumentFile.fromTreeUri(context, uri)?.name
            ?: relative.substringAfterLast('/').ifBlank { volumeLabel }
        return FolderAccess(uri, name, path)
    }
}
