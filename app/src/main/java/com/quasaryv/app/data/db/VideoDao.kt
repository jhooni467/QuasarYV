package com.quasaryv.app.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos")
    fun observeVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos")
    suspend fun allVideos(): List<VideoEntity>

    @Upsert
    suspend fun upsertVideos(items: List<VideoEntity>)

    @Query("DELETE FROM videos WHERE id IN (:ids)")
    suspend fun deleteVideos(ids: List<String>)

    @Query("DELETE FROM videos")
    suspend fun clearVideos()

    @Query("SELECT * FROM video_meta")
    fun observeMeta(): Flow<List<VideoMetaEntity>>

    @Query("SELECT * FROM video_meta")
    suspend fun allMeta(): List<VideoMetaEntity>

    @Query("SELECT * FROM video_meta WHERE id = :id")
    suspend fun getMeta(id: String): VideoMetaEntity?

    @Upsert
    suspend fun upsertMeta(meta: VideoMetaEntity)

    @Query("DELETE FROM video_meta WHERE id = :id")
    suspend fun deleteMeta(id: String)

    @Query("DELETE FROM video_meta")
    suspend fun clearMeta()
}
