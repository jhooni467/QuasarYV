package com.quasaryv.app.data.library

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.quasaryv.app.data.db.QuasarDatabase
import com.quasaryv.app.data.db.VideoMetaEntity
import com.quasaryv.app.data.model.MetaEdit
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.data.model.toVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class LibraryRepository(
    @Suppress("unused") private val context: Context,
    private val db: QuasarDatabase,
    private val scanner: MediaScanner,
) {
    private val dao = db.videoDao()

    /** Vídeos del índice con la personalización aplicada, del más reciente al más antiguo. */
    val videos: Flow<List<Video>> =
        combine(dao.observeVideos(), dao.observeMeta()) { entities, metas ->
            val byId = metas.associateBy { it.id }
            entities.map { it.toVideo(byId[it.id]) }.sortedByDescending { it.dateAddedSec }
        }.flowOn(Dispatchers.Default)

    /** Reconstruye el índice: añade vídeos nuevos, quita los que ya no existen. */
    suspend fun refresh(includeMediaStore: Boolean, trees: List<Uri>) = withContext(Dispatchers.IO) {
        val existing = dao.allVideos().associateBy { it.id }
        val found = LinkedHashMap<String, com.quasaryv.app.data.db.VideoEntity>()
        if (includeMediaStore) scanner.scanMediaStore().forEach { found[it.id] = it }
        val signatures = found.values.map { it.fileName to it.sizeBytes }.toHashSet()
        for (tree in trees) {
            val items = try { scanner.scanTree(tree, existing) } catch (_: Exception) { emptyList() }
            for (item in items) {
                // Evita duplicados si el mismo archivo ya llegó por MediaStore.
                if (signatures.add(item.fileName to item.sizeBytes)) found[item.id] = item
            }
        }
        val removed = (existing.keys - found.keys).toList()
        db.withTransaction {
            removed.chunked(500).forEach { dao.deleteVideos(it) }
            found.values.toList().chunked(500).forEach { dao.upsertVideos(it) }
        }
    }

    suspend fun clear(alsoPersonalization: Boolean) {
        db.withTransaction {
            dao.clearVideos()
            if (alsoPersonalization) dao.clearMeta()
        }
    }

    suspend fun allMeta(): List<VideoMetaEntity> = dao.allMeta()

    suspend fun saveMeta(id: String, edit: MetaEdit) {
        db.withTransaction {
            val old = dao.getMeta(id) ?: VideoMetaEntity(id = id)
            dao.upsertMeta(
                old.copy(
                    title = edit.title.clean(),
                    creator = edit.creator.clean(),
                    creatorImage = edit.creatorImage,
                    category = edit.category.clean(),
                    description = edit.description.clean(),
                    coverVertical = edit.coverVertical,
                    coverHorizontal = edit.coverHorizontal,
                )
            )
        }
    }

    /** Vuelve a los datos originales; conserva favorito y progreso. */
    suspend fun resetMeta(id: String) {
        db.withTransaction {
            val old = dao.getMeta(id) ?: return@withTransaction
            dao.upsertMeta(VideoMetaEntity(id = id, favorite = old.favorite, lastPositionMs = old.lastPositionMs, lastPlayedAt = old.lastPlayedAt))
        }
    }

    suspend fun toggleFavorite(id: String) {
        db.withTransaction {
            val old = dao.getMeta(id) ?: VideoMetaEntity(id = id)
            dao.upsertMeta(old.copy(favorite = !old.favorite))
        }
    }

    suspend fun savePlayback(id: String, positionMs: Long) {
        db.withTransaction {
            val old = dao.getMeta(id) ?: VideoMetaEntity(id = id)
            dao.upsertMeta(old.copy(lastPositionMs = positionMs, lastPlayedAt = System.currentTimeMillis()))
        }
    }

    private fun String?.clean(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}
