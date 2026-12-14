package com.quasaryv.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.quasaryv.app.ui.theme.Motion
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType

/** Diálogo de cristal con entrada elástica. */
@Composable
fun QuasarDialog(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = shown,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.82f, animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)),
            ) {
                Column(
                    Modifier
                        .padding(24.dp)
                        .glass(RoundedCornerShape(32.dp), elevation = 24.dp, solid = true)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                        .padding(24.dp),
                    content = content,
                )
            }
        }
    }
}

/** Aviso breve en la parte superior. */
@Composable
fun QuasarToast(message: String?, modifier: Modifier = Modifier) {
    var last by remember { mutableStateOf("") }
    if (message != null) last = message
    AnimatedVisibility(
        visible = message != null,
        modifier = modifier,
        enter = slideInVertically(spring(dampingRatio = 0.7f, stiffness = 400f)) { -it * 2 } + fadeIn(),
        exit = slideOutVertically(tween(260)) { -it * 2 } + fadeOut(tween(200)),
    ) {
        Row(
            Modifier.glass(RoundedCornerShape(50), elevation = 14.dp, solid = true).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QIcon(QuasarIcons.Check, tint = Q.colors.accentAlt, size = 18.dp)
            Spacer(Modifier.width(10.dp))
            QText(last, style = QType.label, maxLines = 2)
        }
    }
}

/**
 * Pantalla modal estilo hoja: deja ver la app escalada por detrás.
 */
@Composable
fun SheetScaffold(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Q.colors
    val shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp)
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Column(
        modifier
            .fillMaxSize()
            .padding(top = top + 14.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.sheetTop, c.sheetBottom)))
            .border(1.dp, Brush.verticalGradient(listOf(c.borderStart, Color.Transparent)), shape)
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            QText(title, style = QType.headline, maxLines = 1, modifier = Modifier.weight(1f))
            GlassIconButton(QuasarIcons.Close, onClose, size = 44.dp, description = "Cerrar")
        }
        val body = Modifier
            .weight(1f)
            .fillMaxWidth()
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = 20.dp)
        Column(body, verticalArrangement = Arrangement.spacedBy(18.dp), content = content)
        Spacer(Modifier.navigationBarsPadding().height(8.dp))
    }
}
