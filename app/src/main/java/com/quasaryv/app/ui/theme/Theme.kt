package com.quasaryv.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.quasaryv.app.core.findActivity

/** Paleta base de QuasarYV: azul marino, azul espacial, azul eléctrico, cyan y violeta sutil. */
object QuasarPalette {
    val NavyDeep = Color(0xFF040A1C)
    val Navy = Color(0xFF0A1633)
    val Space = Color(0xFF10265E)
    val Electric = Color(0xFF2F6BFF)
    val Cyan = Color(0xFF22D3EE)
    val Violet = Color(0xFF8B5CF6)
}

@Immutable
data class QuasarColors(
    val dark: Boolean,
    val pure: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val blobA: Color,
    val blobB: Color,
    val blobC: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val glassBase: Color,
    val sheenStart: Color,
    val sheenEnd: Color,
    val borderStart: Color,
    val borderEnd: Color,
    val shadow: Color,
    val accent: Color,
    val accentAlt: Color,
    val violet: Color,
    val track: Color,
    val sheetTop: Color,
    val sheetBottom: Color,
    val onAccent: Color,
)

fun quasarColors(dark: Boolean, pure: Boolean): QuasarColors = when {
    dark && pure -> QuasarColors(
        dark = true, pure = true,
        bgTop = Color.Black, bgBottom = Color.Black,
        blobA = Color.Transparent, blobB = Color.Transparent, blobC = Color.Transparent,
        textPrimary = Color(0xFFF4F7FF), textSecondary = Color(0xFFB2BBD0), textTertiary = Color(0xFF7B859D),
        glassBase = Color.White.copy(alpha = 0.08f),
        sheenStart = Color.White.copy(alpha = 0.12f), sheenEnd = Color.White.copy(alpha = 0.01f),
        borderStart = Color.White.copy(alpha = 0.40f), borderEnd = Color.White.copy(alpha = 0.10f),
        shadow = Color.Black,
        accent = Color(0xFF3D7BFF), accentAlt = QuasarPalette.Cyan, violet = QuasarPalette.Violet,
        track = Color.White.copy(alpha = 0.16f),
        sheetTop = Color(0xFF0C0C0E), sheetBottom = Color(0xFF050506),
        onAccent = Color.White,
    )
    dark -> QuasarColors(
        dark = true, pure = false,
        bgTop = QuasarPalette.NavyDeep, bgBottom = Color(0xFF0B1F4D),
        blobA = QuasarPalette.Electric.copy(alpha = 0.50f),
        blobB = QuasarPalette.Cyan.copy(alpha = 0.26f),
        blobC = QuasarPalette.Violet.copy(alpha = 0.28f),
        textPrimary = Color(0xFFF3F7FF), textSecondary = Color(0xFFB4C3E4), textTertiary = Color(0xFF7C8DB5),
        glassBase = Color.White.copy(alpha = 0.075f),
        sheenStart = Color.White.copy(alpha = 0.16f), sheenEnd = Color.White.copy(alpha = 0.02f),
        borderStart = Color.White.copy(alpha = 0.55f), borderEnd = QuasarPalette.Cyan.copy(alpha = 0.22f),
        shadow = Color(0xFF000814),
        accent = Color(0xFF3D7BFF), accentAlt = QuasarPalette.Cyan, violet = QuasarPalette.Violet,
        track = Color.White.copy(alpha = 0.18f),
        sheetTop = Color(0xFF0E2152), sheetBottom = Color(0xFF071029),
        onAccent = Color.White,
    )
    pure -> QuasarColors(
        dark = false, pure = true,
        bgTop = Color.White, bgBottom = Color.White,
        blobA = Color.Transparent, blobB = Color.Transparent, blobC = Color.Transparent,
        textPrimary = Color(0xFF0A1633), textSecondary = Color(0xFF4A5675), textTertiary = Color(0xFF8590AB),
        glassBase = QuasarPalette.Navy.copy(alpha = 0.05f),
        sheenStart = Color.White.copy(alpha = 0.60f), sheenEnd = Color.White.copy(alpha = 0.05f),
        borderStart = QuasarPalette.Navy.copy(alpha = 0.16f), borderEnd = QuasarPalette.Navy.copy(alpha = 0.07f),
        shadow = Color(0xFF0A1633).copy(alpha = 0.55f),
        accent = Color(0xFF2459E6), accentAlt = Color(0xFF0BA5C4), violet = Color(0xFF7447E0),
        track = QuasarPalette.Navy.copy(alpha = 0.12f),
        sheetTop = Color.White, sheetBottom = Color(0xFFF6F8FC),
        onAccent = Color.White,
    )
    else -> QuasarColors(
        dark = false, pure = false,
        bgTop = Color(0xFFF1F6FF), bgBottom = Color(0xFFCFE0FF),
        blobA = QuasarPalette.Electric.copy(alpha = 0.34f),
        blobB = QuasarPalette.Cyan.copy(alpha = 0.30f),
        blobC = QuasarPalette.Violet.copy(alpha = 0.20f),
        textPrimary = Color(0xFF0A1633), textSecondary = Color(0xFF42537D), textTertiary = Color(0xFF7A89AD),
        glassBase = Color.White.copy(alpha = 0.42f),
        sheenStart = Color.White.copy(alpha = 0.75f), sheenEnd = Color.White.copy(alpha = 0.10f),
        borderStart = Color.White.copy(alpha = 0.95f), borderEnd = QuasarPalette.Electric.copy(alpha = 0.22f),
        shadow = Color(0xFF1B3A8A).copy(alpha = 0.55f),
        accent = Color(0xFF2459E6), accentAlt = Color(0xFF0BA5C4), violet = Color(0xFF7447E0),
        track = QuasarPalette.Navy.copy(alpha = 0.14f),
        sheetTop = Color(0xFFF8FBFF), sheetBottom = Color(0xFFDCE8FF),
        onAccent = Color.White,
    )
}

@Composable
private fun anim(target: Color): Color =
    animateColorAsState(target, tween(450), label = "themeColor").value

/** Colores animados: al cambiar Día/Noche o Modo Puro la transición es fluida. */
@Composable
private fun QuasarColors.animated(): QuasarColors = copy(
    bgTop = anim(bgTop), bgBottom = anim(bgBottom),
    blobA = anim(blobA), blobB = anim(blobB), blobC = anim(blobC),
    textPrimary = anim(textPrimary), textSecondary = anim(textSecondary), textTertiary = anim(textTertiary),
    glassBase = anim(glassBase), sheenStart = anim(sheenStart), sheenEnd = anim(sheenEnd),
    borderStart = anim(borderStart), borderEnd = anim(borderEnd), shadow = anim(shadow),
    accent = anim(accent), accentAlt = anim(accentAlt), violet = anim(violet),
    track = anim(track), sheetTop = anim(sheetTop), sheetBottom = anim(sheetBottom),
)

val LocalQuasarColors = staticCompositionLocalOf { quasarColors(dark = true, pure = false) }

/** Acceso corto a los colores del tema: `Q.colors.accent`. */
object Q {
    val colors: QuasarColors
        @Composable @ReadOnlyComposable get() = LocalQuasarColors.current
}

@Composable
fun QuasarTheme(dark: Boolean, pure: Boolean, content: @Composable () -> Unit) {
    val colors = quasarColors(dark, pure).animated()
    val view = LocalView.current
    SideEffect {
        val window = view.context.findActivity()?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalQuasarColors provides colors) { content() }
}
