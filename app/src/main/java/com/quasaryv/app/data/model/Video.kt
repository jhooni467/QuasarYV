package com.quasaryv.app.data.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import com.quasaryv.app.core.defaultTitleFor
import com.quasaryv.app.core.isShortDuration
import com.quasaryv.app.data.db.VideoEntity
import com.quasaryv.app.data.db.VideoMetaEntity

/** Vídeo listo para la interfaz: archivo detectado + personalización del usuario. */
@Immutable
data class Video(
    val id: String,
    val uri: Uri,
    val fileName: String,
    val folderName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val dateAddedSec: Long,
    val dateModifiedSec: Long,
    val defaultTitle: String,
    val title: String,
    val creator: String,
    val creatorImage: String?,
    val category: String?,
    val description: String?,
    val coverVertical: String?,
    val coverHorizontal: String?,
    val favorite: Boolean,
    val lastPositionMs: Long,
    val lastPlayedAt: Long,
) {
    val isShort: Boolean get() = isShortDuration(durationMs)
    val hasProgress: Boolean get() = lastPlayedAt > 0 && lastPositionMs > 5_000 && lastPositionMs < durationMs - 5_000
}

val VideoCategories = listOf("Terror", "Drama", "Películas", "Noticias", "Comedia", "Animación", "Otros")

fun VideoEntity.toVideo(meta: VideoMetaEntity?): Video {
    val fallbackTitle = defaultTitleFor(fileName)
    return Video(
        id = id,
        uri = Uri.parse(uri),
        fileName = fileName,
        folderName = folderName,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        durationMs = durationMs,
        width = width,
        height = height,
        dateAddedSec = dateAddedSec,
        dateModifiedSec = dateModifiedSec,
        defaultTitle = fallbackTitle,
        title = meta?.title ?: fallbackTitle,
        creator = meta?.creator ?: folderName,
        creatorImage = meta?.creatorImage,
        category = meta?.category,
        description = meta?.description,
        coverVertical = meta?.coverVertical,
        coverHorizontal = meta?.coverHorizontal,
        favorite = meta?.favorite ?: false,
        lastPositionMs = meta?.lastPositionMs ?: 0L,
        lastPlayedAt = meta?.lastPlayedAt ?: 0L,
    )
}

/** Cambios que el usuario puede hacer sobre un vídeo desde la pantalla de edición. */
data class MetaEdit(
    val title: String?,
    val creator: String?,
    val creatorImage: String?,
    val category: String?,
    val description: String?,
    val coverVertical: String?,
    val coverHorizontal: String?,
)
