@file:OptIn(ExperimentalFoundationApi::class)

package com.quasaryv.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role

/**
 * Interacción base de TODA la app. Cualquier elemento pulsable la usa:
 *  - escalado con rebote al pulsar,
 *  - reflejo luminoso que nace en el punto exacto del toque,
 *  - háptica opcional y pulsación larga.
 *
 * Colócalo ANTES de `.glass(...)` para que el material escale junto con el contenido.
 */
fun Modifier.quasarPress(
    shape: Shape = RectangleShape,
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    glow: Boolean = true,
    haptic: Boolean = false,
    role: Role? = Role.Button,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    var pressPosition by remember { mutableStateOf(Offset.Unspecified) }
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 450f),
        label = "pressScale",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(if (pressed) 80 else 460),
        label = "pressGlow",
    )
    val haptics = LocalHapticFeedback.current
    val latestClick by rememberUpdatedState(onClick)
    val latestLong by rememberUpdatedState(onLongClick)

    this
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                pressPosition = down.position
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .combinedClickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = role,
            onLongClick = if (onLongClick != null) {
                {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    latestLong?.invoke()
                }
            } else null,
            onClick = {
                if (haptic) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                latestClick()
            },
        )
        .drawWithContent {
            drawContent()
            if (glow && glowAlpha > 0.01f) {
                val center = if (pressPosition.isSpecified) pressPosition else size.center
                val brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.30f * glowAlpha), Color.Transparent),
                    center = center,
                    radius = size.maxDimension * 0.85f,
                )
                when (val outline = shape.createOutline(size, layoutDirection, this)) {
                    is Outline.Rectangle -> drawRect(brush = brush, topLeft = outline.rect.topLeft, size = outline.rect.size)
                    is Outline.Rounded -> drawPath(Path().apply { addRoundRect(outline.roundRect) }, brush)
                    is Outline.Generic -> drawPath(outline.path, brush)
                }
            }
        }
}
