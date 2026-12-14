package com.quasaryv.app.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.text.format.Formatter
import java.text.DateFormat
import java.util.Date
import java.util.Locale

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** 83_000 ms -> "1:23"; 3_723_000 ms -> "1:02:03". */
fun formatDuration(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    val locale = Locale.getDefault()
    return if (h > 0) String.format(locale, "%d:%02d:%02d", h, m, s)
    else String.format(locale, "%d:%02d", m, s)
}

fun formatDate(epochSeconds: Long): String =
    if (epochSeconds <= 0) "—"
    else DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(epochSeconds * 1000))

fun formatSize(context: Context, bytes: Long): String =
    Formatter.formatShortFileSize(context, bytes)

/** Título por defecto de un vídeo a partir del nombre del archivo. */
fun defaultTitleFor(fileName: String): String {
    val base = fileName.substringBeforeLast('.', fileName).replace('_', ' ').trim()
    return base.ifBlank { fileName }
}

/** Un Short es un vídeo de entre 1 ms y 60 s (duración conocida). */
const val SHORT_MAX_MS = 60_000L

fun isShortDuration(durationMs: Long): Boolean = durationMs in 1..SHORT_MAX_MS
