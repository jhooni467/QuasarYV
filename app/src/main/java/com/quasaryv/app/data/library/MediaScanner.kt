package com.quasaryv.app.data.library

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import com.quasaryv.app.data.db.VideoEntity

/**
 * Detecta vídeos locales por dos vías:
 *  1. MediaStore (necesita el permiso de vídeo, completo o parcial).
 *  2. Carpetas autorizadas con el selector del sistema (no necesita permiso general).
 */
class MediaScanner(private val context: Context) {

    private val resolver get() = context.contentResolver

    fun scanMediaStore(): List<VideoEntity> {
        val collection: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DATE_MODIFIED,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        )
        val result = ArrayList<VideoEntity>()
        try {
            resolver.query(collection, projection, null, null, "${MediaStore.Video.Media.DATE_ADDED} DESC")?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val wCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                val hCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                val addedCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val modCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
                val mimeCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
                val bucketCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    result += VideoEntity(
                        id = "ms:$id",
                        uri = ContentUris.withAppendedId(collection, id).toString(),
                        fileName = c.getString(nameCol) ?: "vídeo",
                        folderName = c.getString(bucketCol) ?: "Dispositivo",
                        mimeType = c.getString(mimeCol) ?: "video/*",
                        sizeBytes = c.getLong(sizeCol),
                        durationMs = c.getLong(durCol),
                        width = c.getInt(wCol),
                        height = c.getInt(hCol),
                        dateAddedSec = c.getLong(addedCol),
                        dateModifiedSec = c.getLong(modCol),
                        source = SOURCE_MEDIASTORE,
                    )
                }
            }
        } catch (_: SecurityException) {
            // Permiso revocado: se devuelve lo que haya (nada) y el índice se limpia.
        }
        return result
    }

    /** Recorre una carpeta autorizada (y sus subcarpetas) buscando vídeos. */
    fun scanTree(treeUri: Uri, existing: Map<String, VideoEntity>): List<VideoEntity> {
        val rootName = DocumentFile.fromTreeUri(context, treeUri)?.name ?: "Carpeta"
        val out = ArrayList<VideoEntity>()
        walk(treeUri, DocumentsContract.getTreeDocumentId(treeUri), rootName, 0, existing, out)
        return out
    }

    private fun walk(
        treeUri: Uri,
        parentDocId: String,
        folderName: String,
        depth: Int,
        existing: Map<String, VideoEntity>,
        out: MutableList<VideoEntity>,
    ) {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
        val subFolders = ArrayList<Pair<String, String>>()
        resolver.query(childrenUri, projection, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val docId = c.getString(0) ?: continue
                val name = c.getString(1) ?: continue
                val mime = c.getString(2) ?: ""
                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    if (depth < MAX_DEPTH) subFolders += docId to name
                } else if (mime.startsWith("video/")) {
                    val size = c.getLong(3)
                    val modifiedSec = c.getLong(4) / 1000
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    val id = "doc:$docUri"
                    val previous = existing[id]
                    if (previous != null && previous.sizeBytes == size && previous.dateModifiedSec == modifiedSec) {
                        out += previous.copy(folderName = folderName)
                    } else {
                        val info = readInfo(docUri)
                        out += VideoEntity(
                            id = id,
                            uri = docUri.toString(),
                            fileName = name,
                            folderName = folderName,
                            mimeType = mime,
                            sizeBytes = size,
                            durationMs = info.durationMs,
                            width = info.width,
                            height = info.height,
                            dateAddedSec = modifiedSec,
                            dateModifiedSec = modifiedSec,
                            source = SOURCE_FOLDER,
                        )
                    }
                }
            }
        }
        subFolders.forEach { (docId, name) -> walk(treeUri, docId, name, depth + 1, existing, out) }
    }

    private class Info(val durationMs: Long, val width: Int, val height: Int)

    private fun readInfo(uri: Uri): Info {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            var w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            var h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            if (rotation == 90 || rotation == 270) { val t = w; w = h; h = t }
            Info(duration, w, h)
        } catch (_: Exception) {
            Info(0L, 0, 0)
        } finally {
            try { retriever.release() } catch (_: Exception) { }
        }
    }

    companion object {
        const val SOURCE_MEDIASTORE = "mediastore"
        const val SOURCE_FOLDER = "folder"
        private const val MAX_DEPTH = 8
    }
}
