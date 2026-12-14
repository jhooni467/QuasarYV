package com.quasaryv.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType
import kotlin.math.roundToInt

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
    val c = Q.colors
    val shape = RoundedCornerShape(50)
    val fill = if (primary) Modifier.background(Brush.horizontalGradient(listOf(c.accent.copy(alpha = 0.92f), c.accentAlt.copy(alpha = 0.70f)))) else Modifier
    Row(
        modifier
            .quasarPress(shape = shape, enabled = enabled, haptic = true, onClick = onClick)
            .glass(shape, elevation = 8.dp)
            .then(fill)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = if (primary) c.onAccent else c.textPrimary
        if (icon != null) {
            QIcon(icon, tint = tint, size = 20.dp)
            Spacer(Modifier.width(8.dp))
        }
        QText(text, style = QType.label, color = tint, maxLines = 1)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = Q.colors.textPrimary,
    description: String? = null,
    haptic: Boolean = true,
) {
    Box(
        modifier
            .size(size)
            .quasarPress(shape = CircleShape, haptic = haptic, onClick = onClick)
            .glass(CircleShape, elevation = 8.dp)
            .semantics { if (description != null) contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        QIcon(icon, tint = tint, size = size * 0.46f)
    }
}

@Composable
fun GlassChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Q.colors
    val shape = RoundedCornerShape(50)
    val fill by animateColorAsState(if (selected) c.accent.copy(alpha = 0.55f) else Color.Transparent, tween(260), label = "chipFill")
    Box(
        modifier
            .quasarPress(shape = shape, pressedScale = 0.92f, haptic = true, onClick = onClick)
            .glass(shape, elevation = 4.dp)
            .background(fill)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        QText(text, style = QType.label, color = if (selected) c.onAccent else c.textSecondary, maxLines = 1)
    }
}

/** Interruptor con deformación al pulsar y deslizamiento elástico. */
@Composable
fun GlassSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = Q.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val progress by animateFloatAsState(if (checked) 1f else 0f, spring(dampingRatio = 0.62f, stiffness = 380f), label = "switchProgress")
    val thumbWidth by animateDpAsState(if (pressed) 34.dp else 26.dp, spring(dampingRatio = 0.6f, stiffness = 500f), label = "switchThumb")
    val trackWidth = 56.dp
    val trackColor = lerp(c.track, c.accent, progress)
    Box(
        modifier
            .size(width = trackWidth, height = 32.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, Brush.linearGradient(listOf(c.borderStart, c.borderEnd)), CircleShape)
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(3.dp)
    ) {
        Box(
            Modifier
                .offset { IntOffset(((trackWidth - 6.dp - thumbWidth) * progress).roundToPx(), 0) }
                .width(thumbWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/** Control deslizante con pulgar que crece al arrastrar. Funciona tocando y arrastrando. */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    trackHeight: Dp = 5.dp,
    thumbRadius: Dp = 8.dp,
) {
    val c = Q.colors
    var dragging by remember { mutableStateOf(false) }
    val thumbScale by animateFloatAsState(if (dragging) 1.55f else 1f, spring(dampingRatio = 0.5f, stiffness = 500f), label = "thumb")
    var widthPx by remember { mutableFloatStateOf(1f) }
    val padPx = with(LocalDensity.current) { 12.dp.toPx() }
    val latestChange by rememberUpdatedState(onValueChange)
    val latestFinish by rememberUpdatedState(onValueChangeFinished)
    Box(
        modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { widthPx = it.width.toFloat() }
            .pointerInput(padPx) {
                awaitEachGesture {
                    fun toValue(x: Float): Float {
                        val usable = (widthPx - 2 * padPx).coerceAtLeast(1f)
                        return ((x - padPx) / usable).coerceIn(0f, 1f)
                    }
                    val down = awaitFirstDown(requireUnconsumed = false)
                    dragging = true
                    latestChange(toValue(down.position.x))
                    drag(down.id) { change ->
                        change.consume()
                        latestChange(toValue(change.position.x))
                    }
                    dragging = false
                    latestFinish?.invoke()
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val trackH = trackHeight.toPx()
            val cy = size.height / 2f
            val pad = 12.dp.toPx()
            val usable = (size.width - 2 * pad).coerceAtLeast(1f)
            val x = pad + usable * value.coerceIn(0f, 1f)
            drawRoundRect(c.track, Offset(pad, cy - trackH / 2), Size(usable, trackH), CornerRadius(trackH / 2))
            if (x > pad) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(c.accentAlt, c.accent), startX = pad, endX = pad + usable),
                    topLeft = Offset(pad, cy - trackH / 2),
                    size = Size(x - pad, trackH),
                    cornerRadius = CornerRadius(trackH / 2),
                )
            }
            val r = thumbRadius.toPx() * thumbScale
            drawCircle(Color.White.copy(alpha = 0.22f), r * 1.9f, Offset(x, cy))
            drawCircle(Color.White, r, Offset(x, cy))
        }
    }
}

/** Selector segmentado con indicador deslizante (Día / Noche). */
@Composable
fun GlassSegmented(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = Q.colors
    val shape = RoundedCornerShape(50)
    BoxWithConstraints(modifier.glass(shape, elevation = 4.dp).padding(4.dp)) {
        val segment = maxWidth / options.size
        val indicatorX by animateDpAsState(segment * selectedIndex, spring(dampingRatio = 0.72f, stiffness = 420f), label = "segmentX")
        Box(
            Modifier
                .offset(x = indicatorX)
                .width(segment)
                .height(40.dp)
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(c.accent.copy(alpha = 0.85f), c.accentAlt.copy(alpha = 0.6f))))
        )
        Row {
            options.forEachIndexed { index, label ->
                Box(
                    Modifier
                        .width(segment)
                        .height(40.dp)
                        .quasarPress(shape = shape, pressedScale = 0.94f, haptic = true, role = Role.RadioButton) { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    QText(label, style = QType.label, color = if (index == selectedIndex) c.onAccent else c.textSecondary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leading: ImageVector? = null,
) {
    val c = Q.colors
    val shape = RoundedCornerShape(if (singleLine) 50 else 22)
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(if (focused) c.accentAlt else Color.Transparent, tween(240), label = "fieldBorder")
    Row(
        modifier
            .glass(shape, elevation = 4.dp)
            .border(1.5.dp, borderColor, shape)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
    ) {
        if (leading != null) {
            QIcon(leading, tint = c.textSecondary, size = 20.dp)
            Spacer(Modifier.width(10.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = singleLine,
            minLines = minLines,
            textStyle = QType.body.copy(color = c.textPrimary),
            cursorBrush = SolidColor(c.accentAlt),
            interactionSource = interaction,
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) QText(placeholder, color = c.textTertiary, maxLines = 1, overflow = TextOverflow.Clip)
                    inner()
                }
            },
        )
    }
}

/** Tarjeta de cristal que agrupa filas de ajustes. */
@Composable
fun GlassSection(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        QText(title, style = QType.label, color = Q.colors.textSecondary, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
        Column(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(28.dp), elevation = 10.dp).padding(6.dp),
            content = content,
        )
    }
}

/** Fila de ajuste: icono, título, descripción y acción a la derecha. */
@Composable
fun GlassRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = Q.colors
    val shape = RoundedCornerShape(22.dp)
    val base = if (onClick != null) modifier.quasarPress(shape = shape, pressedScale = 0.98f, haptic = true, onClick = onClick) else modifier
    Row(
        base.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(c.accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) { QIcon(icon, tint = c.accentAlt, size = 20.dp) }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            QText(title, style = QType.bodyStrong, maxLines = 2)
            if (subtitle != null) QText(subtitle, style = QType.caption, color = c.textSecondary, modifier = Modifier.padding(top = 2.dp))
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}
