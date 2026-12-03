package com.nuvio.tv.ui.components

import androidx.compose.foundation.border
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.nuvio.tv.domain.model.CardDepthStyle
import com.nuvio.tv.domain.model.CardDepthSurface
import com.nuvio.tv.domain.model.DEFAULT_CARD_DEPTH_EDGE_COVERAGE

val LocalCardDepthStyle = staticCompositionLocalOf { CardDepthStyle() }

// גווני זכוכית של Apple tvOS משולבים עם רמז כחול-לילה של HBO Max
private val AppleMaxFrostHighlight = Color(0xFFF8FAFC)
private val AppleMaxIceBlueTint = Color(0xFF93C5FD)
private val AppleMaxDeepGlowTint = Color(0xFF3B82F6)

fun Modifier.nuvioCardDepth(
    shape: Shape,
    surface: CardDepthSurface,
    style: CardDepthStyle,
    fallbackBorderAlpha: Float = 0f
): Modifier {
    if (!style.isEnabledFor(surface)) {
        return if (fallbackBorderAlpha > 0f) {
            border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        AppleMaxFrostHighlight.copy(alpha = fallbackBorderAlpha * 1.15f),
                        AppleMaxIceBlueTint.copy(alpha = fallbackBorderAlpha * 0.45f)
                    )
                ),
                shape = shape
            )
        } else {
            this
        }
    }

    return cardDepthVisual(
        shape = shape,
        edgeStrength = style.edgeStrength.toFloat(),
        sheenStrength = style.sheenStrength.toFloat(),
        edgeCoverage = style.edgeCoverage.toFloat()
    )
}

fun Modifier.cardDepthVisual(
    shape: Shape,
    edgeStrength: Float,
    sheenStrength: Float,
    edgeCoverage: Float = DEFAULT_CARD_DEPTH_EDGE_COVERAGE.toFloat()
): Modifier {
    val edgeTop = edgeStrength.coerceIn(0f, 100f) / 100f
    val sheen = sheenStrength.coerceIn(0f, 100f) / 100f
    val coverage = edgeCoverage.coerceIn(0f, 100f) / 100f

    if (edgeTop <= 0f && sheen <= 0f) return this

    val withEdge = if (edgeTop > 0f) {
        border(
            width = 1.15.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    AppleMaxFrostHighlight.copy(alpha = (edgeTop * 1.1f).coerceAtMost(1f)),
                    AppleMaxIceBlueTint.copy(alpha = edgeTop * (0.36f + 0.64f * coverage)),
                    AppleMaxDeepGlowTint.copy(alpha = edgeTop * coverage * 0.85f)
                )
            ),
            shape = shape
        )
    } else {
        this
    }

    return if (sheen > 0f) {
        withEdge.drawWithCache {
            val sheenHeight = size.height * 0.28f
            val sheenBrush = if (sheenHeight > 0f) {
                Brush.linearGradient(
                    colors = listOf(
                        AppleMaxFrostHighlight.copy(alpha = (sheen * 1.15f).coerceAtMost(0.45f)),
                        AppleMaxIceBlueTint.copy(alpha = sheen * 0.35f),
                        Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.35f, sheenHeight)
                )
            } else null
            val sheenSize = Size(size.width, sheenHeight)
            onDrawWithContent {
                drawContent()
                if (sheenBrush != null) {
                    drawRect(brush = sheenBrush, size = sheenSize)
                }
            }
        }
    } else {
        withEdge
    }
}
