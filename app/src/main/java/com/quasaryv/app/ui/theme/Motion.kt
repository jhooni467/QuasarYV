package com.quasaryv.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Constantes de movimiento: las transiciones de pantalla son deliberadamente notorias. */
object Motion {
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Smooth = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    const val TabDurationMs = 680
    const val SheetInMs = 640
    const val SheetOutMs = 520

    /** Inclinación (grados) del carrusel 3D de Inicio. Invertir el signo cambia el sentido. */
    const val CarouselTilt = 34f

    /** Giro (grados) de las pantallas al cambiar de apartado. */
    const val TabTilt = 38f
}

object QType {
    val display = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
    val headline = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
    val title = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp)
    val body = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp)
    val bodyStrong = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    val caption = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Medium, lineHeight = 17.sp)
    val label = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
}
