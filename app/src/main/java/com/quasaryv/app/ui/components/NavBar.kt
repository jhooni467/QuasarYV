package com.quasaryv.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType

enum class Tab(val label: String) {
    Home("Inicio"),
    Shorts("Shorts"),
    Library("Biblioteca");

    val icon: ImageVector
        get() = when (this) {
            Home -> QuasarIcons.Home
            Shorts -> QuasarIcons.Shorts
            Library -> QuasarIcons.Library
        }
}

/** Barra flotante Liquid Glass: solo el apartado activo muestra su nombre. */
@Composable
fun FloatingNavBar(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.glass(CircleShape, elevation = 16.dp).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tab.entries.forEach { tab ->
            NavItem(tab, tab == selected) { onSelect(tab) }
        }
    }
}

@Composable
private fun NavItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val c = Q.colors
    val pill by animateColorAsState(if (selected) c.accent.copy(alpha = 0.34f) else Color.Transparent, tween(320), label = "navPill")
    val edge by animateColorAsState(if (selected) c.accentAlt.copy(alpha = 0.55f) else Color.Transparent, tween(320), label = "navEdge")
    val tint by animateColorAsState(if (selected) c.textPrimary else c.textSecondary, tween(260), label = "navTint")
    Row(
        Modifier
            .quasarPress(shape = CircleShape, pressedScale = 0.9f, haptic = true, role = Role.Tab, onClick = onClick)
            .clip(CircleShape)
            .background(pill)
            .border(1.dp, edge, CircleShape)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QIcon(tab.icon, tint = tint, size = 24.dp)
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(300, delayMillis = 80)) + expandHorizontally(spring(dampingRatio = 0.8f, stiffness = 380f)),
            exit = fadeOut(tween(140)) + shrinkHorizontally(tween(260)),
        ) {
            Row {
                Spacer(Modifier.width(8.dp))
                QText(tab.label, style = QType.label, color = tint, maxLines = 1)
            }
        }
    }
}

/** Botón de Ajustes: independiente de la barra, con el mismo material y borde. */
@Composable
fun SettingsFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassIconButton(
        icon = QuasarIcons.Settings,
        onClick = onClick,
        modifier = modifier,
        size = 56.dp,
        description = "Ajustes",
    )
}
