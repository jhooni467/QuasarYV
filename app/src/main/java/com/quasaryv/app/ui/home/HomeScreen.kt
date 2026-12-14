package com.quasaryv.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quasaryv.app.core.formatDuration
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.permissions.MediaAccess
import com.quasaryv.app.ui.components.AccessActions
import com.quasaryv.app.ui.components.EmptyState
import com.quasaryv.app.ui.components.GlassButton
import com.quasaryv.app.ui.components.GlassIconButton
import com.quasaryv.app.ui.components.QIcon
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarIcons
import com.quasaryv.app.ui.components.VideoActions
import com.quasaryv.app.ui.components.VideoCover
import com.quasaryv.app.ui.components.VideoTile
import com.quasaryv.app.ui.components.glass
import com.quasaryv.app.ui.components.quasarPress
import com.quasaryv.app.ui.theme.Motion
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType
import java.util.Calendar
import kotlin.math.abs

@Composable
fun HomeScreen(
    videos: List<Video>,
    loaded: Boolean,
    scanning: Boolean,
    access: MediaAccess,
    hasFolders: Boolean,
    listState: LazyListState,
    contentPadding: PaddingValues,
    actions: VideoActions,
    accessActions: AccessActions,
) {
    val featured = remember(videos) { videos.take(8) }
    val continueWatching = remember(videos) {
        videos.filter { it.hasProgress }.sortedByDescending { it.lastPlayedAt }.take(12)
    }
    val recommendations = remember(videos) {
        val seed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val shownIds = featured.map { it.id }.toSet()
        videos.filter { it.id !in shownIds }
            .sortedWith(compareByDescending<Video> { it.favorite }.thenBy { (it.id.hashCode() xor seed * 7919) })
            .take(16)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = contentPadding.calculateTopPadding() + 12.dp, bottom = contentPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item { HomeHeader(scanning) }

        if (access == MediaAccess.Partial) {
            item {
                Row(
                    Modifier.padding(horizontal = 24.dp).fillMaxWidth().glass(RoundedCornerShape(24.dp), elevation = 8.dp).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    QText("Acceso parcial: solo ves los vídeos que elegiste.", style = QType.caption, color = Q.colors.textSecondary, modifier = Modifier.weight(1f))
                    GlassButton("Cambiar", accessActions.request)
                }
            }
        }

        if (videos.isEmpty()) {
            item {
                val modifier = Modifier.padding(horizontal = 24.dp)
                when {
                    !loaded || scanning -> EmptyState(
                        title = "Analizando tu dispositivo…",
                        body = "Estamos buscando vídeos para construir tu biblioteca.",
                        modifier = modifier,
                    )
                    access == MediaAccess.Denied && !hasFolders -> EmptyState(
                        title = "Tu biblioteca está vacía",
                        body = "Para mostrar tus vídeos, QuasarYV necesita analizar el contenido multimedia. También puedes autorizar una carpeta concreta sin dar permiso general.",
                        modifier = modifier,
                        primaryLabel = "Analizar contenido multimedia",
                        onPrimary = accessActions.request,
                        secondaryLabel = "Elegir carpeta",
                        onSecondary = accessActions.addFolder,
                    )
                    else -> EmptyState(
                        title = "No hemos encontrado vídeos",
                        body = "Prueba a analizar de nuevo o añade otra carpeta donde guardes tus vídeos.",
                        modifier = modifier,
                        primaryLabel = "Analizar de nuevo",
                        onPrimary = accessActions.rescan,
                        secondaryLabel = "Añadir carpeta",
                        onSecondary = accessActions.addFolder,
                    )
                }
            }
        } else {
            item { SectionTitle("Recientes", "${videos.size} vídeos en tu biblioteca") }
            item { CoverCarousel(featured, actions) }
            if (continueWatching.isNotEmpty()) {
                item { SectionTitle("Continuar viendo", null) }
                item { VideoRow(continueWatching, actions) }
            }
            if (recommendations.isNotEmpty()) {
                item { SectionTitle("Recomendaciones", "Favoritos primero, el resto cambia cada día") }
                item { VideoRow(recommendations, actions) }
            }
        }
    }
}

@Composable
private fun HomeHeader(scanning: Boolean) {
    val c = Q.colors
    Row(Modifier.padding(horizontal = 24.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            QText(
                "QuasarYV",
                style = QType.display,
                brush = Brush.horizontalGradient(listOf(c.textPrimary, c.accentAlt, c.accent)),
            )
            QText(
                if (scanning) "Actualizando tu biblioteca…" else "Tu cine, en tu bolsillo",
                style = QType.caption, color = c.textSecondary,
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String?) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        QText(title, style = QType.title)
        if (subtitle != null) QText(subtitle, style = QType.caption, color = Q.colors.textSecondary)
    }
}

@Composable
private fun VideoRow(list: List<Video>, actions: VideoActions) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(list, key = { it.id }) { video -> VideoTile(video, actions, Modifier.width(172.dp)) }
    }
}

/**
 * Carrusel vertical 3D: la tarjeta central se destaca; las vecinas se inclinan hacia atrás,
 * se encogen y se atenúan. Es el rasgo distintivo de QuasarYV.
 */
@Composable
private fun CoverCarousel(items: List<Video>, actions: VideoActions) {
    val cardHeight = 212.dp
    val areaHeight = 452.dp
    val pagerState = rememberPagerState { items.size }
    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth().height(areaHeight),
        contentPadding = PaddingValues(vertical = (areaHeight - cardHeight) / 2),
        pageSize = PageSize.Fixed(cardHeight),
        pageSpacing = 6.dp,
        beyondViewportPageCount = 2,
        key = { items[it].id },
    ) { page ->
        CarouselCard(
            video = items[page],
            page = page,
            pagerState = pagerState,
            actions = actions,
            modifier = Modifier.padding(horizontal = 26.dp).fillMaxWidth().height(cardHeight),
        )
    }
}

@Composable
private fun CarouselCard(video: Video, page: Int, pagerState: PagerState, actions: VideoActions, modifier: Modifier) {
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier
            .graphicsLayer {
                val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val distance = abs(offset).coerceAtMost(2f)
                cameraDistance = 16f * density
                rotationX = offset.coerceIn(-1.6f, 1.6f) * Motion.CarouselTilt
                val s = 1f - 0.11f * distance
                scaleX = s
                scaleY = s
                alpha = (1f - 0.38f * distance).coerceIn(0.15f, 1f)
                translationY = offset * size.height * 0.16f
            }
            .quasarPress(shape = shape, pressedScale = 0.97f, onLongClick = { actions.more(video) }) { actions.play(video) }
            .glass(shape, elevation = 18.dp)
    ) {
        VideoCover(video, vertical = false, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)), startY = 120f)
            )
        )
        // La información solo aparece plenamente en la tarjeta central.
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 18.dp, end = 84.dp)
                .graphicsLayer {
                    val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    alpha = (1f - abs(offset) * 1.6f).coerceIn(0f, 1f)
                },
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            QText(video.title, style = QType.title, color = Color.White, maxLines = 2)
            QText(
                listOfNotNull(video.creator, video.category, formatDuration(video.durationMs)).joinToString("  ·  "),
                style = QType.caption, color = Color.White.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .size(52.dp)
                .glass(CircleShape, elevation = 6.dp),
            contentAlignment = Alignment.Center,
        ) { QIcon(QuasarIcons.Play, tint = Color.White, size = 28.dp) }
        Row(
            Modifier.align(Alignment.TopEnd).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconButton(
                icon = if (video.favorite) QuasarIcons.Favorite else QuasarIcons.FavoriteOutline,
                onClick = { actions.toggleFavorite(video) },
                size = 40.dp,
                tint = if (video.favorite) Color(0xFFFF5C8A) else Color.White,
                description = "Favorito",
            )
            GlassIconButton(QuasarIcons.Edit, { actions.edit(video) }, size = 40.dp, tint = Color.White, description = "Editar información")
        }
    }
}
