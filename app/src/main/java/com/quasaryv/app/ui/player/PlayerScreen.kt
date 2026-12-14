package com.quasaryv.app.ui.player

import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.provider.Settings
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
import com.quasaryv.app.ui.components.QIcon
import com.quasaryv.app.ui.components.QText
import com.quasaryv.app.ui.components.QuasarIcons
import com.quasaryv.app.ui.components.glass
import com.quasaryv.app.ui.theme.QType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val speeds = listOf(0.5f, 1f, 1.5f, 2f)

private enum class AdjustmentKind { Brightness, Volume }

private data class AdjustmentIndicator(
    val kind: AdjustmentKind,
    val icon: ImageVector,
    val percent: Int,
)

/**
 * Reproductor inmersivo de QuasarYV.
 *
 * Gestos:
 * - Deslizar verticalmente a la izquierda: brillo de esta ventana.
 * - Deslizar verticalmente a la derecha: volumen multimedia.
 * - Doble toque a la izquierda/derecha: retroceder/avanzar 10 segundos.
 * - Toque sencillo: mostrar/ocultar controles.
 *
 * Durante el ajuste de brillo/volumen se oculta toda la interfaz y solo aparece
 * el indicador centrado. No se dibujan controles permanentes para esas acciones.
 */
@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(video: Video, onClose: () -> Unit, onSavePosition: (Long, Long) -> Unit) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val window = activity?.window
    val view = LocalView.current
    val exo = remember(video.id) { ExoPlayer.Builder(context).build() }
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    val scope = rememberCoroutineScope()
    val latestSave by rememberUpdatedState(onSavePosition)

    val maxVolume = remember(audioManager) {
        audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }
    val startingBrightness = remember(window) {
        window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
    val systemBrightness = remember(context, startingBrightness) {
        if (startingBrightness >= 0f) startingBrightness
        else runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128) / 255f
        }.getOrDefault(0.5f)
    }

    var isPlaying by remember { mutableStateOf(true) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(video.durationMs) }
    var controlsVisible by remember { mutableStateOf(true) }
    var scrubbing by remember { mutableStateOf(false) }
    var speedIndex by remember { mutableIntStateOf(1) }
    var landscape by remember { mutableStateOf(false) }
    var currentVolume by remember { mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)) }
    var currentBrightness by remember { mutableStateOf(systemBrightness.coerceIn(0.03f, 1f)) }
    var adjustment by remember { mutableStateOf<AdjustmentIndicator?>(null) }
    var adjustmentToken by remember { mutableIntStateOf(0) }

    val latestBrightness by rememberUpdatedState(currentBrightness)
    val latestVolume by rememberUpdatedState(currentVolume)
    val latestDuration by rememberUpdatedState(duration)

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

    // Mantiene la pantalla encendida mientras el reproductor está abierto.
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // Guarda/restaura el ajuste original de brillo; el gesto solo modifica esta ventana.
    DisposableEffect(window) {
        onDispose {
            window?.let { targetWindow ->
                targetWindow.attributes = targetWindow.attributes.apply {
                    screenBrightness = startingBrightness
                }
            }
        }
    }

    // Modo inmersivo y restauración de las barras del sistema al salir.
    DisposableEffect(Unit) {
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
            if (landscape) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    LaunchedEffect(exo) {
        while (true) {
            if (!scrubbing) position = exo.currentPosition
            val mediaDuration = exo.duration
            if (mediaDuration > 0) duration = mediaDuration
            delay(250)
        }
    }

    LaunchedEffect(controlsVisible, isPlaying, scrubbing, adjustment) {
        if (controlsVisible && isPlaying && !scrubbing && adjustment == null) {
            delay(3500)
            controlsVisible = false
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { exo.pause() }

    fun togglePlay() {
        if (exo.playbackState == Player.STATE_ENDED) exo.seekTo(0)
        if (exo.isPlaying) exo.pause() else exo.play()
    }

    fun applyBrightness(value: Float) {
        val next = value.coerceIn(0.03f, 1f)
        currentBrightness = next
        window?.let { targetWindow ->
            targetWindow.attributes = targetWindow.attributes.apply { screenBrightness = next }
        }
        adjustment = AdjustmentIndicator(
            AdjustmentKind.Brightness,
            QuasarIcons.Brightness,
            (next * 100).roundToInt(),
        )
    }

    fun applyVolume(value: Int) {
        val next = value.coerceIn(0, maxVolume)
        if (next != currentVolume) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
            currentVolume = next
        }
        adjustment = AdjustmentIndicator(
            AdjustmentKind.Volume,
            if (next == 0) QuasarIcons.VolumeOff else QuasarIcons.VolumeOn,
            ((next.toFloat() / maxVolume) * 100).roundToInt(),
        )
    }

    fun finishAdjustment() {
        val token = adjustmentToken
        scope.launch {
            delay(650)
            if (token == adjustmentToken) adjustment = null
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(exo) {
                detectTapGestures(
                    onTap = {
                        if (adjustment == null) controlsVisible = !controlsVisible
                    },
                    onDoubleTap = { offset ->
                        val step = 10_000L
                        val current = exo.currentPosition
                        val total = exo.duration.takeIf { it > 0 } ?: latestDuration
                        exo.seekTo(
                            if (offset.x < size.width / 2f) {
                                (current - step).coerceAtLeast(0L)
                            } else {
                                (current + step).coerceAtMost(total.coerceAtLeast(0L))
                            }
                        )
                        controlsVisible = false
                        adjustment = null
                    },
                )
            }
            .pointerInput(maxVolume) {
                var target: AdjustmentKind? = null
                var dragStartValue = 0f
                var dragDistance = 0f
                detectVerticalDragGestures(
                    onDragStart = { start ->
                        target = if (start.x < size.width / 2f) AdjustmentKind.Brightness else AdjustmentKind.Volume
                        dragStartValue = when (target) {
                            AdjustmentKind.Brightness -> latestBrightness
                            AdjustmentKind.Volume -> latestVolume.toFloat()
                            null -> 0f
                        }
                        dragDistance = 0f
                        adjustmentToken += 1
                        controlsVisible = false
                        adjustment = when (target) {
                            AdjustmentKind.Brightness -> AdjustmentIndicator(
                                AdjustmentKind.Brightness, QuasarIcons.Brightness,
                                (latestBrightness * 100).roundToInt(),
                            )
                            AdjustmentKind.Volume -> AdjustmentIndicator(
                                AdjustmentKind.Volume,
                                if (latestVolume == 0) QuasarIcons.VolumeOff else QuasarIcons.VolumeOn,
                                ((latestVolume.toFloat() / maxVolume) * 100).roundToInt(),
                            )
                            null -> null
                        }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragDistance += dragAmount
                        when (target) {
                            AdjustmentKind.Brightness -> {
                                val next = dragStartValue - (dragDistance / size.height) * 1.35f
                                applyBrightness(next)
                            }
                            AdjustmentKind.Volume -> {
                                val delta = -(dragDistance / size.height) * maxVolume * 1.8f
                                applyVolume((dragStartValue + delta).roundToInt())
                            }
                            null -> Unit
                        }
                    },
                    onDragEnd = { finishAdjustment() },
                    onDragCancel = { finishAdjustment() },
                )
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = exo
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        AnimatedVisibility(
            visible = controlsVisible && adjustment == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.68f),
                            0.28f to Color.Transparent,
                            0.68f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.82f),
                        )
                    )
                    .safeDrawingPadding()
                    .padding(horizontal = 22.dp, vertical = 18.dp)
            ) {
                // Encabezado claro y ancho, con el título alineado en una sola línea.
                Row(
                    Modifier.align(Alignment.TopStart).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassIconButton(
                        icon = QuasarIcons.Back,
                        onClick = onClose,
                        size = 54.dp,
                        tint = Color.White,
                        description = "Volver",
                    )
                    QText(
                        video.title,
                        style = QType.headline,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.weight(1f).padding(start = 16.dp),
                    )
                }

                // Controles simétricos: retroceder, pausa/reproducción y avanzar.
                Row(
                    Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassIconButton(
                        icon = QuasarIcons.Replay10,
                        onClick = { exo.seekTo((exo.currentPosition - 10_000).coerceAtLeast(0L)) },
                        size = 70.dp,
                        tint = Color.White,
                        description = "Retroceder 10 segundos",
                    )
                    GlassIconButton(
                        icon = if (isPlaying) QuasarIcons.Pause else QuasarIcons.Play,
                        onClick = { togglePlay() },
                        size = 94.dp,
                        tint = Color.White,
                        description = if (isPlaying) "Pausar" else "Reproducir",
                    )
                    GlassIconButton(
                        icon = QuasarIcons.Forward10,
                        onClick = { exo.seekTo((exo.currentPosition + 10_000).coerceAtMost(duration.coerceAtLeast(0L))) },
                        size = 70.dp,
                        tint = Color.White,
                        description = "Avanzar 10 segundos",
                    )
                }

                // Información y progreso ocupan toda la franja inferior.
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            QText("REPRODUCIENDO", style = QType.label, color = Color.White.copy(alpha = 0.76f), maxLines = 1)
                            QText(video.title, style = QType.headline, color = Color.White, maxLines = 2)
                        }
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
                            size = 52.dp,
                            tint = Color.White,
                            description = "Girar pantalla",
                        )
                    }

                    GlassSlider(
                        value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                        onValueChange = { value ->
                            scrubbing = true
                            position = (value * duration).toLong()
                            exo.seekTo(position)
                        },
                        onValueChangeFinished = { scrubbing = false },
                        trackHeight = 8.dp,
                        thumbRadius = 9.dp,
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        QText(formatDuration(position), style = QType.bodyStrong, color = Color.White)
                        QText(formatDuration(duration), style = QType.bodyStrong, color = Color.White.copy(alpha = 0.75f))
                    }
                }
            }
        }

        // El único elemento visible durante los gestos verticales: icono + porcentaje.
        AnimatedVisibility(
            visible = adjustment != null,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn() + scaleIn(initialScale = 0.78f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
        ) {
            val indicator = adjustment
            if (indicator != null) {
                Column(
                    Modifier
                        .size(width = 148.dp, height = 148.dp)
                        .glass(RoundedCornerShape(36.dp), elevation = 20.dp, solid = true)
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(36.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    QIcon(indicator.icon, tint = Color.White, size = 34.dp)
                    QText("${indicator.percent}%", style = QType.display, color = Color.White)
                }
            }
        }
    }
}
