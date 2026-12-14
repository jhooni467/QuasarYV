package com.quasaryv.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.quasaryv.app.core.formatDuration
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType
import com.quasaryv.app.ui.theme.QuasarPalette

/** Acciones comunes sobre un vídeo; se pasan agrupadas para mantener los parámetros estables. */
@Immutable
class VideoActions(
    val play: (Video) -> Unit,
    val edit: (Video) -> Unit,
    val toggleFavorite: (Video) -> Unit,
    val more: (Video) -> Unit,
)

/** Acciones para conseguir acceso a vídeos (permiso, carpeta o reescaneo). */
@Immutable
class AccessActions(
    val request: () -> Unit,
    val addFolder: () -> Unit,
    val rescan: () -> Unit,
)

/**
 * Portada de un vídeo: la personalizada (vertical u horizontal) o, si no hay, un fotograma del propio vídeo.
 */
@Composable
fun VideoCover(video: Video, vertical: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val custom = if (vertical) video.coverVertical ?: video.coverHorizontal else video.coverHorizontal ?: video.coverVertical
    val request = remember(video.id, custom) {
        ImageRequest.Builder(context)
            .data(custom ?: video.uri)
            .videoFrameMillis((video.durationMs / 10).coerceIn(0L, 3000L))
            .crossfade(true)
            .build()
    }
    Box(
        modifier.background(
            Brush.linearGradient(listOf(QuasarPalette.Space, QuasarPalette.Navy, QuasarPalette.Violet.copy(alpha = 0.45f)))
        )
    ) {
        AsyncImage(model = request, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun DurationBadge(durationMs: Long, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.58f)).padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        QText(formatDuration(durationMs), style = QType.caption, color = Color.White, maxLines = 1)
    }
}

/** Mosaico horizontal 16:9 usado en las filas de Inicio. */
@Composable
fun VideoTile(video: Video, actions: VideoActions, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .quasarPress(shape = shape, pressedScale = 0.95f, onLongClick = { actions.more(video) }) { actions.play(video) },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(94.dp).glass(shape, elevation = 8.dp)) {
            VideoCover(video, vertical = false, modifier = Modifier.fillMaxSize())
            DurationBadge(video.durationMs, Modifier.align(Alignment.BottomEnd).padding(8.dp))
        }
        QText(video.title, style = QType.label, maxLines = 1, modifier = Modifier.padding(horizontal = 4.dp))
        QText(video.creator, style = QType.caption, color = Q.colors.textSecondary, maxLines = 1, modifier = Modifier.padding(horizontal = 4.dp))
    }
}

/** Estado vacío con una invitación a actuar. */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    primaryLabel: String? = null,
    onPrimary: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().glass(RoundedCornerShape(32.dp), elevation = 14.dp).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QText(title, style = QType.title)
        QText(body, style = QType.body, color = Q.colors.textSecondary)
        Spacer(Modifier.height(6.dp))
        if (primaryLabel != null && onPrimary != null) {
            GlassButton(primaryLabel, onPrimary, Modifier.fillMaxWidth(), primary = true)
        }
        if (secondaryLabel != null && onSecondary != null) {
            GlassButton(secondaryLabel, onSecondary, Modifier.fillMaxWidth(), icon = QuasarIcons.Folder)
        }
    }
}
