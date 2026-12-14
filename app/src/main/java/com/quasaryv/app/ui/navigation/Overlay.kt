package com.quasaryv.app.ui.navigation

/** Pantallas que se abren encima de los tres apartados principales. */
sealed interface Overlay {
    data object Settings : Overlay
    data object Folders : Overlay
    data class Player(val videoId: String) : Overlay
    data class Edit(val videoId: String) : Overlay
}

/** Profundidad para decidir la animación: 0 = nada, 1 = hoja, 2 = subpantalla de una hoja. */
fun Overlay?.depth(): Int = when (this) {
    null -> 0
    Overlay.Folders -> 2
    else -> 1
}
