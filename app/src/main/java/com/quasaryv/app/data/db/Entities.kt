package com.quasaryv.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Catálogo/índice de vídeos detectados. Se puede borrar sin tocar los archivos originales. */
@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val uri: String,
    val fileName: String,
    val folderName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val dateAddedSec: Long,
    val dateModifiedSec: Long,
    val source: String,
)

/** Datos personalizados por el usuario, asociados al id del vídeo. */
@Entity(tableName = "video_meta")
data class VideoMetaEntity(
    @PrimaryKey val id: String,
    val title: String? = null,
    val creator: String? = null,
    val creatorImage: String? = null,
    val category: String? = null,
    val description: String? = null,
    val coverVertical: String? = null,
    val coverHorizontal: String? = null,
    val favorite: Boolean = false,
    val lastPositionMs: Long = 0L,
    val lastPlayedAt: Long = 0L,
)
