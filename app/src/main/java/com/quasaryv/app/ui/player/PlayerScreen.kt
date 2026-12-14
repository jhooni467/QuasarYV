package com.quasaryv.app.ui.player

import android.content.pm.ActivityInfo
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.quasaryv.app.core.findActivity
import com.quasaryv.app.core.formatDuration
import com.quasaryv.app.data.model.Video
import com.quasaryv.app.ui.components.GlassButton
import com.quasaryv.app.ui.components.GlassIconButton
import com.quasaryv.app.ui.components.GlassSlider
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarIcons
import com.quasaryv.app.ui.theme.QType
import kotlinx.coroutines.delay

private val speeds = listOf(0.5f, 1f, 1.5f, 2f)

/** Reproductor a pantalla completa con controles de cristal que se ocultan solos. */
@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(video: Video, onClose: () -> Unit, onSavePosition: (Long, Long) -> Unit) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val view = LocalView.current
    val exo = remember(video.id) { ExoPlayer.Builder(context).build() }
    val latestSave by rememberUpdatedState(onSavePosition)

    var isPlaying by remember { mutableStateOf(true) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(video.durationMs) }
    var controlsVisible by remember { mutableStateOf(true) }
    var scrubbing by remember { mutableStateOf(false) }
    var speedIndex by remember { mutableIntStateOf(1) }
    var landscape by remember { mutableStateOf(false) }

    DisposableEffect(exo) {
        exo.setMediaItem(MediaItem.fromUri(video.uri))
        if (video.hasProgress) exo.seekTo(video.lastPositionMs)
        exo.prepare()
        exo.playWhenReady = true
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
        }
        exo.addListener(listener)
        onDispose {
            exo.removeListener(listener)
            latestSave(exo.currentPosition, exo.duration.coerceAtLeast(0L))
            exo.release()
        }
    }

    // Pantalla inmersiva mientras se reproduce.
    DisposableEffect(Unit) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    LaunchedEffect(landscape) {
        activity?.requestedOrientation =
            if (landscape) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    LaunchedEffect(exo) {
        while (true) {
            if (!scrubbing) position = exo.currentPosition
            val d = exo.duration
            if (d > 0) duration = d
            delay(250)
        }
    }
    LaunchedEffect(controlsVisible, isPlaying, scrubbing) {
        if (controlsVisible && isPlaying && !scrubbing) {
            delay(3500)
            controlsVisible = false
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { exo.pause() }

    fun togglePlay() {
        if (exo.playbackState == Player.STATE_ENDED) exo.seekTo(0)
        if (exo.isPlaying) exo.pause() else exo.play()
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = exo
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                controlsVisible = !controlsVisible
            }
        )
        AnimatedVisibility(visible = controlsVisible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.6f),
                        0.3f to Color.Transparent,
                        0.7f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.7f),
                    )
                ).safeDrawingPadding().padding(16.dp)
            ) {
                Row(Modifier.align(Alignment.TopStart).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    GlassIconButton(QuasarIcons.Back, onClose, description = "Volver")
                    QText(video.title, style = QType.title, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f).padding(horizontal = 14.dp))
                }
                Row(
                    Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassButton("−10 s", { exo.seekTo((exo.currentPosition - 10_000).coerceAtLeast(0)) })
                    GlassIconButton(
                        icon = if (isPlaying) QuasarIcons.Pause else QuasarIcons.Play,
                        onClick = { togglePlay() },
                        size = 76.dp,
                        description = if (isPlaying) "Pausar" else "Reproducir",
                    )
                    GlassButton("+10 s", { exo.seekTo(exo.currentPosition + 10_000) })
                }
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                    GlassSlider(
                        value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                        onValueChange = { value ->
                            scrubbing = true
                            position = (value * duration).toLong()
                            exo.seekTo(position)
                        },
                        onValueChangeFinished = { scrubbing = false },
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        QText("${formatDuration(position)} / ${formatDuration(duration)}", style = QType.caption, color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            GlassButton(
                                text = if (speeds[speedIndex] == 1f) "1×" else "${speeds[speedIndex]}×",
                                onClick = {
                                    speedIndex = (speedIndex + 1) % speeds.size
                                    exo.playbackParameters = PlaybackParameters(speeds[speedIndex])
                                },
                            )
                            GlassIconButton(
                                icon = QuasarIcons.Fullscreen,
                                onClick = { landscape = !landscape },
                                size = 44.dp,
                                description = "Girar pantalla",
                            )
                        }
                    }
                }
            }
        }
    }
}
