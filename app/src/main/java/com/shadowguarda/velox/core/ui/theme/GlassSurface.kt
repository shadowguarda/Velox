package com.shadowguarda.velox.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Lightweight frosted glass surface using layered translucent fills and a 1.dp inner
 * hairline border instead of expensive real-time RenderEffect blurs, keeping mid-range
 * ARM64 GPUs (e.g., Realme Narzo 50A / Mali-G52) locked at 60fps.
 */
@Composable
fun Modifier.veloxGlass(
    shape: Shape = RoundedCornerShape(20.dp),
    strong: Boolean = false,
    borderWidth: Dp = 1.dp,
    tint: Color? = null
): Modifier {
    val tokens = LocalVeloxGlass.current
    val baseFill = tint ?: if (strong) tokens.glassFillStrong else tokens.glassFill
    val topSheen = if (tokens.isDark) Color(0x18FFFFFF) else Color(0x66FFFFFF)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(topSheen, baseFill)
            ),
            shape = shape
        )
        .border(
            width = borderWidth,
            color = tokens.glassBorder,
            shape = shape
        )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    strong: Boolean = false,
    tint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.veloxGlass(shape = shape, strong = strong, tint = tint),
        content = content
    )
}
