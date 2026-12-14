package com.quasaryv.app.data.library

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Copia las imágenes elegidas por el usuario (portadas, imagen de canal) al almacenamiento
 * privado de la app, reducidas y en JPEG. Así no dependen del archivo original ni de permisos.
 */
class ImageStore(private val context: Context) {

    private val dir: File get() = File(context.filesDir, "covers").apply { mkdirs() }

    suspend fun importImage(source: Uri, maxSide: Int = 1600): String? = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = context.contentResolver.openInputStream(source)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return@withContext null
            val file = File(dir, "img_${System.nanoTime()}.jpg")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            bitmap.recycle()
            Uri.fromFile(file).toString()
        } catch (_: Exception) {
            null
        }
    }

    /** Borra una imagen solo si es una de las que guardó la propia app. */
    fun delete(uriString: String?) {
        if (uriString.isNullOrBlank()) return
        try {
            val file = File(Uri.parse(uriString).path ?: return)
            if (file.parentFile == dir && file.exists()) file.delete()
        } catch (_: Exception) {
        }
    }
}
