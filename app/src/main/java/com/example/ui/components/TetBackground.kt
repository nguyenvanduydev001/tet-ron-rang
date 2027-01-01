package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.LocalTetAccentPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Layered Vietnamese lacquer red background with subtle Dong Son bronze drum
 * concentric geometry drawn procedurally on Compose Canvas.
 */
@Composable
fun TetBackground(
    isEveHighlight: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalTetAccentPalette.current
    val topColor by animateColorAsState(
        targetValue = palette.backgroundTop,
        animationSpec = tween(650),
        label = "bgTop"
    )
    val midColor by animateColorAsState(
        targetValue = palette.backgroundMid,
        animationSpec = tween(650),
        label = "bgMid"
    )
    val bottomColor by animateColorAsState(
        targetValue = palette.backgroundBottom,
        animationSpec = tween(650),
        label = "bgBottom"
    )
    val goldColor by animateColorAsState(
        targetValue = palette.primaryGold,
        animationSpec = tween(650),
        label = "bgGold"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, midColor, bottomColor, topColor)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val minDim = minOf(w, h)
            val heroCenter = Offset(w * 0.5f, h * 0.30f)

            // Warm lantern radial glow behind hero emblem & title
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glowTint.copy(alpha = if (isEveHighlight) 0.42f else 0.24f),
                        goldColor.copy(alpha = if (isEveHighlight) 0.16f else 0.08f),
                        Color.Transparent
                    ),
                    center = heroCenter,
                    radius = minDim * if (isEveHighlight) 0.92f else 0.72f
                ),
                center = heroCenter,
                radius = minDim * 0.95f
            )

            // Lower subtle crimson-gold vignette aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        goldColor.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.88f),
                    radius = minDim * 0.65f
                ),
                center = Offset(w * 0.5f, h * 0.88f),
                radius = minDim * 0.65f
            )

            // Procedural Dong Son bronze drum concentric rings watermark
            val ringStroke = Stroke(width = 1.2f)
            val drumRadii = listOf(0.26f, 0.35f, 0.46f, 0.60f, 0.76f)
            drumRadii.forEachIndexed { index, factor ->
                val alpha = (0.14f - index * 0.02f).coerceAtLeast(0.04f)
                drawCircle(
                    color = goldColor.copy(alpha = if (isEveHighlight) alpha * 1.4f else alpha),
                    radius = minDim * factor,
                    center = heroCenter,
                    style = ringStroke
                )
            }

            // 12 subtle radial sun-star rays inspired by the Dong Son center star
            val starOuter = minDim * 0.34f
            val starInner = minDim * 0.21f
            val rayPath = Path()
            val rayCount = 12
            for (i in 0 until rayCount) {
                val angle = (i * 2.0 * PI / rayCount) - PI / 2.0
                val halfSpread = PI / (rayCount * 2.4)
                val tipX = heroCenter.x + (cos(angle) * starOuter).toFloat()
                val tipY = heroCenter.y + (sin(angle) * starOuter).toFloat()
                val leftX = heroCenter.x + (cos(angle - halfSpread) * starInner).toFloat()
                val leftY = heroCenter.y + (sin(angle - halfSpread) * starInner).toFloat()
                val rightX = heroCenter.x + (cos(angle + halfSpread) * starInner).toFloat()
                val rightY = heroCenter.y + (sin(angle + halfSpread) * starInner).toFloat()

                rayPath.moveTo(leftX, leftY)
                rayPath.lineTo(tipX, tipY)
                rayPath.lineTo(rightX, rightY)
                rayPath.close()
            }
            drawPath(
                path = rayPath,
                color = goldColor.copy(alpha = if (isEveHighlight) 0.11f else 0.055f)
            )

            // Ornamental tick dots along the middle bronze drum ring
            val tickRadius = minDim * 0.405f
            val tickCount = 36
            for (i in 0 until tickCount) {
                val angle = i * 2.0 * PI / tickCount
                val x = heroCenter.x + (cos(angle) * tickRadius).toFloat()
                val y = heroCenter.y + (sin(angle) * tickRadius).toFloat()
                drawCircle(
                    color = goldColor.copy(alpha = if (i % 3 == 0) 0.20f else 0.09f),
                    radius = if (i % 3 == 0) 3.2f else 1.8f,
                    center = Offset(x, y)
                )
            }

            // Corner silk lattice accents (top-left & top-right)
            val cornerSize = minDim * 0.16f
            val cornerColor = goldColor.copy(alpha = 0.22f)
            val cornerStroke = Stroke(width = 1.6f)
            // Top-left geometric frame corner
            drawLine(cornerColor, Offset(24f, 64f), Offset(24f, 64f + cornerSize * 0.65f), 1.6f)
            drawLine(cornerColor, Offset(24f, 64f), Offset(24f + cornerSize * 0.65f, 64f), 1.6f)
            drawRect(
                color = cornerColor,
                topLeft = Offset(30f, 70f),
                size = androidx.compose.ui.geometry.Size(14f, 14f),
                style = cornerStroke
            )
            // Top-right geometric frame corner
            drawLine(cornerColor, Offset(w - 24f, 64f), Offset(w - 24f, 64f + cornerSize * 0.65f), 1.6f)
            drawLine(cornerColor, Offset(w - 24f, 64f), Offset(w - 24f - cornerSize * 0.65f, 64f), 1.6f)
            drawRect(
                color = cornerColor,
                topLeft = Offset(w - 44f, 70f),
                size = androidx.compose.ui.geometry.Size(14f, 14f),
                style = cornerStroke
            )
        }
        content()
    }
}
