package com.quasaryv.app.ui.shorts

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.permissions.MediaAccess
import com.quasaryv.app.ui.components.AccessActions
import com.quasaryv.app.ui.components.EmptyState
import com.quasaryv.app.ui.components.GlassIconButton
import com.quasaryv.app.ui.components.GlassSlider
import com.quasaryv.app.ui.components.QIcon
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarIcons
import com.quasaryv.app.ui.components.VideoActions
import com.quasaryv.app.ui.components.VideoCover
import com.quasaryv.app.ui.components.glass
import com.quasaryv.app.ui.theme.QType
import com.quasaryv.app.ui.theme.QuasarPalette
import kotlinx.coroutines.delay

@Composable
fun ShortsScreen(
    shorts: List<Video>,
    libraryEmpty: Boolean,
    access: MediaAccess,
    active: Boolean,
    contentPadding: PaddingValues,
    actions: VideoActions,
    accessActions: AccessActions,
) {
    if (shorts.isEmpty()) {
        Box(
            Modifier.fillMaxSize().padding(top = contentPadding.calculateTopPadding()).padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (libraryEmpty && access == MediaAccess.Denied) {
                EmptyState(
                    title = "Aún no hay Shorts",
                    body = "Los Shorts son vídeos de tu dispositivo de 60 segundos o menos. Permite que QuasarYV analice el contenido multimedia o autoriza una carpeta.",
                    primaryLabel = "Analizar contenido multimedia", onPrimary = accessActions.request,
                    secondaryLabel = "Elegir carpeta", onSecondary = accessActions.addFolder,
                )
            } else {
                EmptyState(
                    title = "Aún no hay Shorts",
                    body = "Aquí aparecen los vídeos de tu biblioteca que duran 60 segundos o menos. Los más largos no se muestran como Shorts.",
                    primaryLabel = "Analizar de nuevo", onPrimary = accessActions.rescan,
                )
            }
        }
        return
    }
    ShortsPager(shorts, active, contentPadding, actions)
}

@OptIn(UnstableApi::class)
@Composable
private fun ShortsPager(shorts: List<Video>, active: Boolean, contentPadding: PaddingValues, actions: VideoActions) {
    val context = LocalContext.current
    val pagerState = rememberPagerState { shorts.size }
    val exo = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = false
        }
    }
    var paused by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var firstFrame by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var scrubbing by remember { mutableStateOf(false) }
    val currentId = shorts.getOrNull(pagerState.settledPage)?.id

    DisposableEffect(exo) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() { firstFrame = true }
        }
        exo.addListener(listener)
        onDispose {
            exo.removeListener(listener)
            exo.release()
        }
    }
    LaunchedEffect(currentId) {
        firstFrame = false
        paused = false
        progress = 0f
        val video = shorts.getOrNull(pagerState.settledPage) ?: return@LaunchedEffect
        exo.setMediaItem(MediaItem.fromUri(video.uri))
        exo.prepare()
    }
    LaunchedEffect(active, paused) { exo.playWhenReady = active && !paused }
    LaunchedEffect(muted) { exo.volume = if (muted) 0f else 1f }
    LaunchedEffect(exo) {
        while (true) {
            if (!scrubbing) {
                val duration = exo.duration
                progress = if (duration > 0) (exo.currentPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f
            }
            delay(120)
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { exo.pause() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { exo.playWhenReady = active && !paused }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        key = { shorts[it].id },
    ) { page ->
        val video = shorts[page]
        val isCurrent = page == pagerState.settledPage
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            VideoCover(video, vertical = true, modifier = Modifier.fillMaxSize())
            if (isCurrent) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            player = exo
                        }
                    },
                    update = { view ->
                        view.resizeMode =
                            if (video.width > video.height && video.height > 0) AspectRatioFrameLayout.RESIZE_MODE_FIT
                            else AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    },
                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = if (firstFrame) 1f else 0f },
                )
            }
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.85f),
                    )
                )
            )
            // Toque en el vídeo: pausa o reanuda.
            Box(
                Modifier.fillMaxSize().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { if (isCurrent) paused = !paused }
            )
            AnimatedVisibility(
                visible = paused && isCurrent,
                modifier = Modifier.align(Alignment.Center),
                enter = fadeIn() + scaleIn(spring(dampingRatio = 0.55f, stiffness = 400f), initialScale = 0.5f),
                exit = fadeOut() + scaleOut(targetScale = 1.4f),
            ) {
                Box(Modifier.size(84.dp).glass(CircleShape, elevation = 10.dp), contentAlignment = Alignment.Center) {
                    QIcon(QuasarIcons.Play, tint = Color.White, size = 44.dp)
                }
            }

            // Controles flotantes (derecha).
            Column(
                Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = contentPadding.calculateBottomPadding() + 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Avatar(video)
                GlassIconButton(
                    icon = if (video.favorite) QuasarIcons.Favorite else QuasarIcons.FavoriteOutline,
                    onClick = { actions.toggleFavorite(video) },
                    tint = if (video.favorite) Color(0xFFFF5C8A) else Color.White,
                    description = "Favorito",
                )
                GlassIconButton(
                    icon = if (muted) QuasarIcons.VolumeOff else QuasarIcons.VolumeOn,
                    onClick = { muted = !muted },
                    tint = Color.White,
                    description = if (muted) "Activar sonido" else "Silenciar",
                )
                GlassIconButton(QuasarIcons.Edit, { actions.edit(video) }, tint = Color.White, description = "Editar información")
            }

            // Información (izquierda) y barra de progreso.
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, end = 86.dp, bottom = contentPadding.calculateBottomPadding() + 56.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                QText("@" + video.creator.replace(" ", ""), style = QType.bodyStrong, color = Color.White, maxLines = 1)
                QText(video.title, style = QType.title, color = Color.White, maxLines = 2)
                if (!video.description.isNullOrBlank()) {
                    QText(video.description, style = QType.caption, color = Color.White.copy(alpha = 0.8f), maxLines = 2)
                }
                if (!video.category.isNullOrBlank()) {
                    Box(
                        Modifier.clip(RoundedCornerShape(50)).background(QuasarPalette.Electric.copy(alpha = 0.55f)).padding(horizontal = 10.dp, vertical = 3.dp)
                    ) { QText(video.category, style = QType.caption, color = Color.White, maxLines = 1) }
                }
            }
            GlassSlider(
                value = if (isCurrent) progress else 0f,
                onValueChange = { value ->
                    if (isCurrent) {
                        scrubbing = true
                        progress = value
                        val duration = exo.duration
                        if (duration > 0) exo.seekTo((value * duration).toLong())
                    }
                },
                onValueChangeFinished = { scrubbing = false },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 8.dp, end = 8.dp, bottom = contentPadding.calculateBottomPadding() + 6.dp),
            )
        }
    }
}

@Composable
private fun Avatar(video: Video) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(QuasarPalette.Space)
            .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (video.creatorImage != null) {
            AsyncImage(model = video.creatorImage, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        } else {
            QText(video.creator.take(1).uppercase(), style = QType.title, color = Color.White)
        }
    }
}
