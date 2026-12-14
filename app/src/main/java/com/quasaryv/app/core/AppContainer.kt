package com.quasaryv.app.core

import android.content.Context
import androidx.room.Room
import com.quasaryv.app.data.db.QuasarDatabase
import com.quasaryv.app.data.library.FolderRepository
import com.quasaryv.app.data.library.ImageStore
import com.quasaryv.app.data.library.LibraryRepository
import com.quasaryv.app.data.library.MediaScanner
import com.quasaryv.app.data.prefs.SettingsRepository

/** Inyección de dependencias manual: suficiente y sin librerías extra en esta etapa. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: QuasarDatabase =
        Room.databaseBuilder(appContext, QuasarDatabase::class.java, "quasaryv.db").build()

    val settingsRepository = SettingsRepository(appContext)
    val folderRepository = FolderRepository(appContext)
    val imageStore = ImageStore(appContext)
    val libraryRepository = LibraryRepository(appContext, database, MediaScanner(appContext))
}
