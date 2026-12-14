package com.quasaryv.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.quasaryv.app.ui.theme.Q
import com.quasaryv.app.ui.theme.QType

@Composable
fun QText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = QType.body,
    color: Color = Q.colors.textPrimary,
    brush: Brush? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign = TextAlign.Unspecified,
) {
    val resolved = if (brush != null) style.copy(brush = brush, textAlign = textAlign)
    else style.copy(color = color, textAlign = textAlign)
    BasicText(text = text, modifier = modifier, style = resolved, maxLines = maxLines, overflow = overflow)
}

@Composable
fun QIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = Q.colors.textPrimary,
    size: Dp = 24.dp,
) {
    Image(
        imageVector = icon,
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}
