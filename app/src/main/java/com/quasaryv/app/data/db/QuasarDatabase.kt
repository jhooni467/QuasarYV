package com.quasaryv.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [VideoEntity::class, VideoMetaEntity::class], version = 1, exportSchema = false)
abstract class QuasarDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
}
