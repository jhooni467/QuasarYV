package com.quasaryv.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quasaryv.app.ui.theme.Q

/**
 * Material «Liquid Glass» de QuasarYV: relleno translúcido, reflejo diagonal,
 * borde luminoso degradado y sombra con profundidad.
 */
@Composable
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 12.dp,
    solid: Boolean = false,
): Modifier {
    val c = Q.colors
    val border = Brush.linearGradient(listOf(c.borderStart, c.borderEnd.copy(alpha = c.borderEnd.alpha * 0.8f), c.borderStart.copy(alpha = c.borderStart.alpha * 0.25f)))
    return this
        .shadow(elevation, shape, clip = false, ambientColor = c.shadow, spotColor = c.shadow)
        .clip(shape)
        .then(if (solid) Modifier.background(Brush.verticalGradient(listOf(c.sheetTop, c.sheetBottom))) else Modifier)
        .background(c.glassBase)
        .drawBehind {
            drawRect(
                Brush.linearGradient(
                    colors = listOf(c.sheenStart, c.sheenEnd, Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
            )
        }
        .border(1.dp, border, shape)
}
