package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * High-performance Apple-style Liquid Glass background mesh.
 * Draws layered luminous pastel/aurora orbs once on Canvas without heavy per-frame blur overhead,
 * so translucent glass cards & floating navigation bars sparkle smoothly at 60/120fps.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                // Soft vertical base canvas
                val baseBrush = if (isDark) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF150D22),
                            Color(0xFF1B1028),
                            Color(0xFF120B1C),
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFF3DAE7),
                            Color(0xFFEAD4E6),
                            Color(0xFFEFDDE6),
                        )
                    )
                }
                drawRect(brush = baseBrush)

                val w = size.width
                val h = size.height

                // Luminous liquid rose orb (top-left)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) listOf(Color(0x66E83D84), Color.Transparent)
                        else listOf(Color(0x66F585B2), Color.Transparent),
                        center = Offset(w * 0.14f, h * 0.12f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.14f, h * 0.12f)
                )

                // Soft sky-cyan glass refraction orb (mid-right)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) listOf(Color(0x4D3FA8F5), Color.Transparent)
                        else listOf(Color(0x558ED0FF), Color.Transparent),
                        center = Offset(w * 0.92f, h * 0.42f),
                        radius = w * 0.78f
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * 0.92f, h * 0.42f)
                )

                // Warm lavender-peach orb (bottom-left)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDark) listOf(Color(0x4D8E5AE8), Color.Transparent)
                        else listOf(Color(0x52C9A8F5), Color.Transparent),
                        center = Offset(w * 0.22f, h * 0.86f),
                        radius = w * 0.80f
                    ),
                    radius = w * 0.80f,
                    center = Offset(w * 0.22f, h * 0.86f)
                )
            },
        content = content
    )
}

/**
 * Translucent Apple-style Liquid Glass modifier with memoized specular diagonal sheen
 * and luminous rim border (zero-shadow-jank for buttery-smooth 60/120fps scrolling).
 */
@Composable
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    @Suppress("UNUSED_PARAMETER") elevation: Dp = 4.dp,
    strong: Boolean = false,
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val fillBrush = remember(isDark, tintColor, strong) {
        if (isDark) {
            val top = (tintColor ?: Color(0xFFFFFFFF)).copy(alpha = if (strong) 0.20f else 0.14f)
            val mid = (tintColor ?: Color(0xFFD8B8E8)).copy(alpha = if (strong) 0.11f else 0.08f)
            val bot = (tintColor ?: Color(0xFF2B1C3D)).copy(alpha = if (strong) 0.34f else 0.26f)
            Brush.linearGradient(listOf(top, mid, bot))
        } else {
            val top = (tintColor ?: Color(0xFFFFF8FB)).copy(alpha = if (strong) 0.80f else 0.70f)
            val mid = (tintColor ?: Color(0xFFF6E7EF)).copy(alpha = if (strong) 0.64f else 0.52f)
            val bot = (tintColor ?: Color(0xFFEDD7E5)).copy(alpha = if (strong) 0.72f else 0.58f)
            Brush.linearGradient(listOf(top, mid, bot))
        }
    }

    val rimBrush = remember(isDark) {
        if (isDark) {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.44f),
                    Color(0xFFFFA6CC).copy(alpha = 0.20f),
                    Color(0xFF8CD2FF).copy(alpha = 0.24f),
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFFF5B8D2).copy(alpha = 0.58f),
                    Color(0xFFC2DDF5).copy(alpha = 0.65f),
                )
            )
        }
    }

    return this
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .border(BorderStroke(1.25.dp, rimBrush), shape = shape)
}

/** Tinted translucent liquid glass header brush (soft rose-pink glass banner). */
@Composable
fun liquidHeaderBrush(): Brush {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xD961163E),
                Color(0xCC91245C),
                Color(0xCC4B2A7A),
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xE6B52259),
                Color(0xE0D43E78),
                Color(0xDCE86A9C),
            )
        )
    }
}
