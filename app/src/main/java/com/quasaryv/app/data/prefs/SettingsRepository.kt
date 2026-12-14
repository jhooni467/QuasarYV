package com.quasaryv.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.quasarDataStore by preferencesDataStore(name = "quasar_settings")

data class UserSettings(
    val darkMode: Boolean = true,
    val pureMode: Boolean = false,
    /** El usuario ya vio el diálogo de permisos del sistema al menos una vez. */
    val permissionRequested: Boolean = false,
    /** Tras «Borrar Biblioteca» no se reconstruye sola hasta que el usuario lo pida. */
    val libraryCleared: Boolean = false,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val Dark = booleanPreferencesKey("dark_mode")
        val Pure = booleanPreferencesKey("pure_mode")
        val PermissionRequested = booleanPreferencesKey("permission_requested")
        val LibraryCleared = booleanPreferencesKey("library_cleared")
    }

    val settings: Flow<UserSettings> = context.quasarDataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            UserSettings(
                darkMode = prefs[Keys.Dark] ?: true,
                pureMode = prefs[Keys.Pure] ?: false,
                permissionRequested = prefs[Keys.PermissionRequested] ?: false,
                libraryCleared = prefs[Keys.LibraryCleared] ?: false,
            )
        }

    suspend fun setDarkMode(value: Boolean) { context.quasarDataStore.edit { it[Keys.Dark] = value } }
    suspend fun setPureMode(value: Boolean) { context.quasarDataStore.edit { it[Keys.Pure] = value } }
    suspend fun setPermissionRequested(value: Boolean) { context.quasarDataStore.edit { it[Keys.PermissionRequested] = value } }
    suspend fun setLibraryCleared(value: Boolean) { context.quasarDataStore.edit { it[Keys.LibraryCleared] = value } }
}
