package com.quasaryv.app.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.quasaryv.app.core.formatDate
import com.quasaryv.app.core.formatDuration
import com.quasaryv.app.core.formatSize
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.permissions.MediaAccess
import com.quasaryv.app.ui.components.AccessActions
import com.quasaryv.app.ui.components.DurationBadge
import com.quasaryv.app.ui.components.EmptyState
import com.quasaryv.app.ui.components.GlassButton
import com.quasaryv.app.ui.components.GlassChip
import com.quasaryv.app.ui.components.GlassIconButton
import com.quasaryv.app.ui.components.GlassTextField
import com.quasaryv.app.ui.components.QIcon
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarDialog
import com.quasaryv.app.ui.components.QuasarIcons
import com.quasaryv.app.ui.components.VideoActions
import com.quasaryv.app.ui.components.VideoCover
import com.quasaryv.app.ui.components.glass
import com.quasaryv.app.ui.components.quasarPress
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType

private const val FILTER_ALL = "__all"
private const val FILTER_FAV = "__fav"
private const val FILTER_SHORTS = "__shorts"
private val sortLabels = listOf("Recientes", "Nombre", "Duración", "Tamaño")

@Composable
fun LibraryScreen(
    videos: List<Video>,
    loaded: Boolean,
    scanning: Boolean,
    access: MediaAccess,
    hasFolders: Boolean,
    gridState: LazyGridState,
    contentPadding: PaddingValues,
    actions: VideoActions,
    accessActions: AccessActions,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(FILTER_ALL) }
    var gridMode by rememberSaveable { mutableStateOf(true) }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }

    val categories = remember(videos) { videos.mapNotNull { it.category }.distinct().sorted() }
    val shown = remember(videos, query, filter, sortIndex) {
        val q = query.trim().lowercase()
        videos.asSequence()
            .filter {
                when (filter) {
                    FILTER_ALL -> true
                    FILTER_FAV -> it.favorite
                    FILTER_SHORTS -> it.isShort
                    else -> it.category == filter
                }
            }
            .filter { q.isEmpty() || it.title.lowercase().contains(q) || it.creator.lowercase().contains(q) }
            .toList()
            .let { list ->
                when (sortIndex) {
                    1 -> list.sortedBy { it.title.lowercase() }
                    2 -> list.sortedByDescending { it.durationMs }
                    3 -> list.sortedByDescending { it.sizeBytes }
                    else -> list.sortedByDescending { it.dateAddedSec }
                }
            }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(if (gridMode) 2 else 1),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding(),
        ),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        QText("Biblioteca", style = QType.display)
                        QText(
                            if (scanning) "Actualizando…" else "${videos.size} vídeos",
                            style = QType.caption, color = Q.colors.textSecondary,
                        )
                    }
                    GlassIconButton(QuasarIcons.Refresh, accessActions.rescan, size = 44.dp, description = "Analizar de nuevo")
                }
                if (access == MediaAccess.Partial) {
                    Row(
                        Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp), elevation = 6.dp).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QText("Acceso parcial: solo ves los vídeos que elegiste.", style = QType.caption, color = Q.colors.textSecondary, modifier = Modifier.weight(1f))
                        GlassButton("Cambiar", accessActions.request)
                    }
                }
                if (videos.isNotEmpty()) {
                    GlassTextField(query, { query = it }, "Buscar por título o creador", Modifier.fillMaxWidth(), leading = QuasarIcons.Search)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item { GlassChip("Todos", filter == FILTER_ALL, { filter = FILTER_ALL }) }
                        item { GlassChip("Favoritos", filter == FILTER_FAV, { filter = FILTER_FAV }) }
                        item { GlassChip("Shorts", filter == FILTER_SHORTS, { filter = FILTER_SHORTS }) }
                        items(categories) { cat -> GlassChip(cat, filter == cat, { filter = cat }) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassButton(sortLabels[sortIndex], { sortIndex = (sortIndex + 1) % sortLabels.size }, icon = QuasarIcons.Sort)
                        Spacer(Modifier.weight(1f))
                        GlassIconButton(
                            icon = if (gridMode) QuasarIcons.List else QuasarIcons.Grid,
                            onClick = { gridMode = !gridMode },
                            size = 44.dp,
                            description = if (gridMode) "Ver como lista" else "Ver como cuadrícula",
                        )
                    }
                }
            }
        }

        if (videos.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                when {
                    !loaded || scanning -> EmptyState("Analizando tu dispositivo…", "Estamos construyendo tu biblioteca.")
                    access == MediaAccess.Denied && !hasFolders -> EmptyState(
                        title = "Aún no hay vídeos",
                        body = "Permite que QuasarYV analice el contenido multimedia o autoriza una carpeta concreta.",
                        primaryLabel = "Analizar contenido multimedia", onPrimary = accessActions.request,
                        secondaryLabel = "Elegir carpeta", onSecondary = accessActions.addFolder,
                    )
                    else -> EmptyState(
                        title = "No hemos encontrado vídeos",
                        body = "Analiza de nuevo o añade otra carpeta.",
                        primaryLabel = "Analizar de nuevo", onPrimary = accessActions.rescan,
                        secondaryLabel = "Añadir carpeta", onSecondary = accessActions.addFolder,
                    )
                }
            }
        } else if (shown.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState("Sin resultados", "Ningún vídeo coincide con la búsqueda o el filtro actual.")
            }
        } else {
            items(shown, key = { it.id }) { video ->
                if (gridMode) LibraryGridCard(video, actions) else LibraryListRow(video, actions)
            }
        }
    }
}

@Composable
private fun LibraryGridCard(video: Video, actions: VideoActions) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.72f)
            .quasarPress(shape = shape, pressedScale = 0.95f, onLongClick = { actions.more(video) }) { actions.play(video) }
            .glass(shape, elevation = 10.dp)
    ) {
        VideoCover(video, vertical = true, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)), startY = 200f)
            )
        )
        DurationBadge(video.durationMs, Modifier.align(Alignment.TopStart).padding(10.dp))
        if (video.favorite) {
            QIcon(QuasarIcons.Favorite, Modifier.align(Alignment.TopEnd).padding(12.dp), tint = Color(0xFFFF5C8A), size = 20.dp)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            QText(video.title, style = QType.label, color = Color.White, maxLines = 2)
            QText(video.creator, style = QType.caption, color = Color.White.copy(alpha = 0.75f), maxLines = 1)
        }
    }
}

@Composable
private fun LibraryListRow(video: Video, actions: VideoActions) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .quasarPress(shape = shape, pressedScale = 0.97f, onLongClick = { actions.more(video) }) { actions.play(video) }
            .glass(shape, elevation = 8.dp)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(132.dp).aspectRatio(16f / 9f).glass(RoundedCornerShape(16.dp), elevation = 0.dp)) {
            VideoCover(video, vertical = false, modifier = Modifier.fillMaxSize())
            DurationBadge(video.durationMs, Modifier.align(Alignment.BottomEnd).padding(6.dp))
        }
        Column(Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            QText(video.title, style = QType.bodyStrong, maxLines = 2)
            QText(listOfNotNull(video.creator, video.category).joinToString("  ·  "), style = QType.caption, color = Q.colors.textSecondary, maxLines = 1)
            val res = if (video.width > 0 && video.height > 0) "${video.width}×${video.height}" else null
            QText(listOfNotNull(res, formatSize(context, video.sizeBytes)).joinToString("  ·  "), style = QType.caption, color = Q.colors.textTertiary, maxLines = 1)
            QText(formatDate(video.dateAddedSec), style = QType.caption, color = Q.colors.textTertiary, maxLines = 1)
        }
        if (video.favorite) QIcon(QuasarIcons.Favorite, tint = Color(0xFFFF5C8A), size = 20.dp)
    }
}

/** Menú de opciones de un vídeo (pulsación larga): acciones e información del archivo. */
@Composable
fun VideoActionsDialog(video: Video, actions: VideoActions, onDismiss: () -> Unit) {
    val context = LocalContext.current
    QuasarDialog(onDismiss = onDismiss) {
        QText(video.title, style = QType.title, maxLines = 2)
        Spacer(Modifier.height(14.dp))
        GlassButton("Reproducir", { onDismiss(); actions.play(video) }, Modifier.fillMaxWidth(), icon = QuasarIcons.Play, primary = true)
        Spacer(Modifier.height(10.dp))
        GlassButton("Editar información", { onDismiss(); actions.edit(video) }, Modifier.fillMaxWidth(), icon = QuasarIcons.Edit)
        Spacer(Modifier.height(10.dp))
        GlassButton(
            if (video.favorite) "Quitar de favoritos" else "Añadir a favoritos",
            { actions.toggleFavorite(video); onDismiss() },
            Modifier.fillMaxWidth(),
            icon = if (video.favorite) QuasarIcons.FavoriteOutline else QuasarIcons.Favorite,
        )
        Spacer(Modifier.height(18.dp))
        QText("Información del archivo", style = QType.label, color = Q.colors.textSecondary)
        Spacer(Modifier.height(6.dp))
        InfoLine("Archivo", video.fileName)
        InfoLine("Carpeta", video.folderName)
        InfoLine("Duración", formatDuration(video.durationMs))
        InfoLine("Tamaño", formatSize(context, video.sizeBytes))
        if (video.width > 0) InfoLine("Resolución", "${video.width}×${video.height}")
        InfoLine("Formato", video.mimeType)
        InfoLine("Fecha", formatDate(video.dateModifiedSec.takeIf { it > 0 } ?: video.dateAddedSec))
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        QText(label, style = QType.caption, color = Q.colors.textTertiary, modifier = Modifier.width(88.dp))
        QText(value, style = QType.caption, maxLines = 2, modifier = Modifier.weight(1f))
    }
}
