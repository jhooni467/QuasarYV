package com.quasaryv.app.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

enum class MediaAccess { Full, Partial, Denied }

/**
 * Permisos de vídeo correctos para cada versión de Android.
 *  - 34+: READ_MEDIA_VIDEO (completo) o READ_MEDIA_VISUAL_USER_SELECTED (parcial).
 *  - 33:  READ_MEDIA_VIDEO.
 *  - ≤32: READ_EXTERNAL_STORAGE.
 */
object MediaPermissions {

    fun required(): Array<String> = when {
        Build.VERSION.SDK_INT >= 34 -> arrayOf(
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        )
        Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
        else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    /** Permiso que se consulta para saber si el sistema aún permite mostrar el diálogo. */
    fun primaryPermission(): String = required().first()

    fun current(context: Context): MediaAccess {
        fun granted(permission: String) =
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        return when {
            Build.VERSION.SDK_INT >= 34 -> when {
                granted(Manifest.permission.READ_MEDIA_VIDEO) -> MediaAccess.Full
                granted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) -> MediaAccess.Partial
                else -> MediaAccess.Denied
            }
            Build.VERSION.SDK_INT >= 33 ->
                if (granted(Manifest.permission.READ_MEDIA_VIDEO)) MediaAccess.Full else MediaAccess.Denied
            else ->
                if (granted(Manifest.permission.READ_EXTERNAL_STORAGE)) MediaAccess.Full else MediaAccess.Denied
        }
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
