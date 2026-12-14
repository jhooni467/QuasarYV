package com.quasaryv.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.quasaryv.app.ui.theme.Q
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private class Star(val x: Float, val y: Float, val size: Float, val phase: Float)

private val stars = List(48) { i ->
    val r = Random(i * 31 + 7)
    Star(r.nextFloat(), r.nextFloat(), 0.6f + r.nextFloat() * 1.5f, r.nextFloat())
}

/**
 * Fondo vivo: gradiente espacial con tres focos de luz que derivan lentamente y estrellas que
 * titilan. Solo se redibuja (no se recompone) y se desactiva en Modo Puro.
 */
@Composable
fun QuasarBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = Q.colors
    Box(modifier.fillMaxSize().background(c.bgTop)) {
        if (!c.pure) {
            val transition = rememberInfiniteTransition(label = "background")
            val p1 = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(19000, easing = LinearEasing), RepeatMode.Reverse), label = "p1")
            val p2 = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Reverse), label = "p2")
            val p3 = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(33000, easing = LinearEasing), RepeatMode.Reverse), label = "p3")
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom)))
                val w = size.width
                val h = size.height
                val big = size.maxDimension * 0.75f
                blob(Offset(w * (0.10f + 0.70f * p1.value), h * (0.08f + 0.22f * p2.value)), big, c.blobA)
                blob(Offset(w * (0.95f - 0.75f * p2.value), h * (0.52f + 0.20f * p3.value)), big * 0.85f, c.blobB)
                blob(Offset(w * (0.15f + 0.60f * p3.value), h * (0.92f - 0.25f * p1.value)), big * 0.9f, c.blobC)
                if (c.dark) {
                    stars.forEach { s ->
                        val twinkle = 0.25f + 0.6f * abs(sin((p3.value * 2f + s.phase * 2f) * PI.toFloat()))
                        drawCircle(
                            color = Color.White.copy(alpha = twinkle * 0.7f),
                            radius = s.size,
                            center = Offset(s.x * w + (p1.value - 0.5f) * 14f * s.size, s.y * h),
                        )
                    }
                }
            }
        }
        content()
    }
}

private fun DrawScope.blob(center: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = radius),
        radius = radius,
        center = center,
    )
}
