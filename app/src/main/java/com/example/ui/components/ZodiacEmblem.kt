package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.model.ZodiacAnimal
import com.example.ui.theme.LocalTetAccentPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CreamFur = Color(0xFFFFF8EC)
private val CreamShade = Color(0xFFF0DFC2)
private val HoneyHorn = Color(0xFFE6AC45)
private val HornRidge = Color(0xFFB57A1F)
private val CheekPink = Color(0xFFFF9EA6)
private val InnerEarPink = Color(0xFFF4B6B8)
private val EspressoDark = Color(0xFF3A1F18)
private val CollarRed = Color(0xFFD9262E)
private val BellGold = Color(0xFFFFD666)
private val MonkeyFur = Color(0xFFCC7F3E)
private val RoosterComb = Color(0xFFE62E35)
private val DogFur = Color(0xFFECA855)

/**
 * Cute Vietnamese folk-chibi zodiac medallion with slow-rotating golden halo
 * drawn procedurally on Compose Canvas.
 */
@Composable
fun ZodiacEmblem(
    animal: ZodiacAnimal,
    isEveHighlight: Boolean,
    effectsEnabled: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 152.dp
) {
    val palette = LocalTetAccentPalette.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var haloRotation by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(effectsEnabled, lifecycleOwner) {
        if (!effectsEnabled) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        val speedDegPerSec = if (isEveHighlight) 24f else 11f
                        haloRotation = (haloRotation + speedDegPerSec * dtSec) % 360f
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isEveHighlight) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "emblemScale"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { this.contentDescription = contentDescription }
    ) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = minOf(cx, cy)

        // Warm radiant backdrop glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.primaryGold.copy(alpha = if (isEveHighlight) 0.48f else 0.30f),
                    palette.glowTint.copy(alpha = if (isEveHighlight) 0.22f else 0.10f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = r * 1.06f
            ),
            radius = r * 1.06f,
            center = Offset(cx, cy)
        )

        // Slow-rotating golden lotus sunburst halo
        rotate(degrees = haloRotation, pivot = Offset(cx, cy)) {
            val rayCount = 12
            val rayPath = Path()
            for (i in 0 until rayCount) {
                val angle = i * 2.0 * PI / rayCount
                val halfSpread = PI / (rayCount * 2.6)
                val innerR = r * 0.72f
                val outerR = r * if (i % 2 == 0) 0.96f else 0.87f
                val tipX = cx + (cos(angle) * outerR).toFloat()
                val tipY = cy + (sin(angle) * outerR).toFloat()
                val lx = cx + (cos(angle - halfSpread) * innerR).toFloat()
                val ly = cy + (sin(angle - halfSpread) * innerR).toFloat()
                val rx = cx + (cos(angle + halfSpread) * innerR).toFloat()
                val ry = cy + (sin(angle + halfSpread) * innerR).toFloat()
                rayPath.moveTo(lx, ly)
                rayPath.lineTo(tipX, tipY)
                rayPath.lineTo(rx, ry)
                rayPath.close()
            }
            drawPath(
                path = rayPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.highlightGold.copy(alpha = 0.78f),
                        palette.primaryGold.copy(alpha = 0.28f)
                    ),
                    center = Offset(cx, cy),
                    radius = r * 0.98f
                )
            )

            // Orbiting tiny golden pearl dots
            val dotCount = 12
            for (i in 0 until dotCount) {
                val angle = (i * 2.0 * PI / dotCount) + (PI / dotCount)
                val dx = cx + (cos(angle) * r * 0.90f).toFloat()
                val dy = cy + (sin(angle) * r * 0.90f).toFloat()
                drawCircle(
                    color = palette.highlightGold.copy(alpha = 0.92f),
                    radius = r * 0.026f,
                    center = Offset(dx, dy)
                )
            }
        }

        // Main circular medallion base
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF9E1A22),
                    Color(0xFF6B0B14),
                    Color(0xFF3E060B)
                ),
                center = Offset(cx - r * 0.14f, cy - r * 0.18f),
                radius = r * 0.80f
            ),
            radius = r * 0.72f,
            center = Offset(cx, cy)
        )

        // Brushed gold rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(palette.highlightGold, palette.primaryGold, palette.secondaryAccent),
                start = Offset(cx - r * 0.72f, cy - r * 0.72f),
                end = Offset(cx + r * 0.72f, cy + r * 0.72f)
            ),
            radius = r * 0.72f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.055f)
        )

        // Subtle inner fine ring
        drawCircle(
            color = palette.highlightGold.copy(alpha = 0.35f),
            radius = r * 0.64f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.015f)
        )

        when (animal) {
            ZodiacAnimal.GOAT -> drawCuteGoat(cx, cy, r)
            ZodiacAnimal.MONKEY -> drawCuteMonkey(cx, cy, r)
            ZodiacAnimal.ROOSTER -> drawCuteRooster(cx, cy, r)
            ZodiacAnimal.DOG -> drawCuteDog(cx, cy, r)
        }
    }
}

private fun DrawScope.drawCuteGoat(cx: Float, cy: Float, r: Float) {
    // 1. Curved honey-gold horns behind head
    val hornStroke = Stroke(width = r * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val leftHorn = Path().apply {
        moveTo(cx - r * 0.14f, cy - r * 0.22f)
        cubicTo(
            cx - r * 0.24f, cy - r * 0.56f,
            cx - r * 0.48f, cy - r * 0.50f,
            cx - r * 0.44f, cy - r * 0.28f
        )
    }
    val rightHorn = Path().apply {
        moveTo(cx + r * 0.14f, cy - r * 0.22f)
        cubicTo(
            cx + r * 0.24f, cy - r * 0.56f,
            cx + r * 0.48f, cy - r * 0.50f,
            cx + r * 0.44f, cy - r * 0.28f
        )
    }
    drawPath(leftHorn, color = HoneyHorn, style = hornStroke)
    drawPath(rightHorn, color = HoneyHorn, style = hornStroke)
    // Delicate horn ridge stripes
    val ridgeStroke = Stroke(width = r * 0.024f, cap = StrokeCap.Round)
    drawLine(HornRidge, Offset(cx - r * 0.26f, cy - r * 0.36f), Offset(cx - r * 0.18f, cy - r * 0.39f), ridgeStroke.width)
    drawLine(HornRidge, Offset(cx - r * 0.35f, cy - r * 0.42f), Offset(cx - r * 0.30f, cy - r * 0.48f), ridgeStroke.width)
    drawLine(HornRidge, Offset(cx + r * 0.26f, cy - r * 0.36f), Offset(cx + r * 0.18f, cy - r * 0.39f), ridgeStroke.width)
    drawLine(HornRidge, Offset(cx + r * 0.35f, cy - r * 0.42f), Offset(cx + r * 0.30f, cy - r * 0.48f), ridgeStroke.width)

    // 2. Cute drooping ears with rosy inner ears
    val leftEar = Path().apply {
        moveTo(cx - r * 0.24f, cy - r * 0.07f)
        cubicTo(cx - r * 0.52f, cy - r * 0.14f, cx - r * 0.58f, cy + r * 0.06f, cx - r * 0.46f, cy + r * 0.14f)
        cubicTo(cx - r * 0.36f, cy + r * 0.16f, cx - r * 0.26f, cy + r * 0.08f, cx - r * 0.24f, cy - r * 0.07f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + r * 0.24f, cy - r * 0.07f)
        cubicTo(cx + r * 0.52f, cy - r * 0.14f, cx + r * 0.58f, cy + r * 0.06f, cx + r * 0.46f, cy + r * 0.14f)
        cubicTo(cx + r * 0.36f, cy + r * 0.16f, cx + r * 0.26f, cy + r * 0.08f, cx + r * 0.24f, cy - r * 0.07f)
        close()
    }
    drawPath(leftEar, color = CreamFur)
    drawPath(rightEar, color = CreamFur)
    drawOval(
        color = InnerEarPink,
        topLeft = Offset(cx - r * 0.47f, cy - r * 0.02f),
        size = Size(r * 0.17f, r * 0.10f)
    )
    drawOval(
        color = InnerEarPink,
        topLeft = Offset(cx + r * 0.30f, cy - r * 0.02f),
        size = Size(r * 0.17f, r * 0.10f)
    )

    // 3. Cute little chin goatee tuft
    val beard = Path().apply {
        moveTo(cx - r * 0.11f, cy + r * 0.28f)
        quadraticTo(cx - r * 0.04f, cy + r * 0.46f, cx, cy + r * 0.46f)
        quadraticTo(cx + r * 0.05f, cy + r * 0.46f, cx + r * 0.11f, cy + r * 0.28f)
        close()
    }
    drawPath(beard, color = CreamShade)

    // 4. Festive red collar ribbon + tiny golden bell
    drawRoundRect(
        color = CollarRed,
        topLeft = Offset(cx - r * 0.26f, cy + r * 0.30f),
        size = Size(r * 0.52f, r * 0.095f),
        cornerRadius = CornerRadius(r * 0.05f, r * 0.05f)
    )
    drawRoundRect(
        color = BellGold,
        topLeft = Offset(cx - r * 0.26f, cy + r * 0.30f),
        size = Size(r * 0.52f, r * 0.095f),
        cornerRadius = CornerRadius(r * 0.05f, r * 0.05f),
        style = Stroke(width = r * 0.015f)
    )
    drawCircle(color = BellGold, radius = r * 0.068f, center = Offset(cx, cy + r * 0.40f))
    drawCircle(color = EspressoDark, radius = r * 0.016f, center = Offset(cx, cy + r * 0.415f))

    // 5. Soft plump chibi goat face
    drawOval(
        color = CreamShade,
        topLeft = Offset(cx - r * 0.32f, cy - r * 0.22f),
        size = Size(r * 0.64f, r * 0.56f)
    )
    drawOval(
        color = CreamFur,
        topLeft = Offset(cx - r * 0.31f, cy - r * 0.24f),
        size = Size(r * 0.62f, r * 0.53f)
    )

    // 6. Fluffy cloud wool crest on top of head
    drawCircle(color = CreamFur, radius = r * 0.125f, center = Offset(cx - r * 0.12f, cy - r * 0.24f))
    drawCircle(color = CreamFur, radius = r * 0.145f, center = Offset(cx, cy - r * 0.28f))
    drawCircle(color = CreamFur, radius = r * 0.125f, center = Offset(cx + r * 0.12f, cy - r * 0.24f))

    // 7. Rosy peach blush cheeks
    drawOval(
        color = CheekPink.copy(alpha = 0.72f),
        topLeft = Offset(cx - r * 0.26f, cy + r * 0.06f),
        size = Size(r * 0.13f, r * 0.08f)
    )
    drawOval(
        color = CheekPink.copy(alpha = 0.72f),
        topLeft = Offset(cx + r * 0.13f, cy + r * 0.06f),
        size = Size(r * 0.13f, r * 0.08f)
    )

    // 8. Bright expressive eyes with sparkle catchlights
    val leftEye = Offset(cx - r * 0.14f, cy - r * 0.02f)
    val rightEye = Offset(cx + r * 0.14f, cy - r * 0.02f)
    drawCircle(color = EspressoDark, radius = r * 0.056f, center = leftEye)
    drawCircle(color = EspressoDark, radius = r * 0.056f, center = rightEye)
    drawCircle(color = Color.White, radius = r * 0.022f, center = Offset(leftEye.x - r * 0.018f, leftEye.y - r * 0.02f))
    drawCircle(color = Color.White, radius = r * 0.022f, center = Offset(rightEye.x - r * 0.018f, rightEye.y - r * 0.02f))
    drawCircle(color = Color.White.copy(alpha = 0.8f), radius = r * 0.01f, center = Offset(leftEye.x + r * 0.018f, leftEye.y + r * 0.018f))
    drawCircle(color = Color.White.copy(alpha = 0.8f), radius = r * 0.01f, center = Offset(rightEye.x + r * 0.018f, rightEye.y + r * 0.018f))

    // 9. Cute tiny nose & cheerful smile
    val nose = Path().apply {
        moveTo(cx - r * 0.048f, cy + r * 0.085f)
        lineTo(cx + r * 0.048f, cy + r * 0.085f)
        lineTo(cx, cy + r * 0.14f)
        close()
    }
    drawPath(nose, color = EspressoDark)

    val smileStroke = Stroke(width = r * 0.026f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val smile = Path().apply {
        moveTo(cx - r * 0.085f, cy + r * 0.175f)
        quadraticTo(cx - r * 0.04f, cy + r * 0.225f, cx, cy + r * 0.165f)
        quadraticTo(cx + r * 0.04f, cy + r * 0.225f, cx + r * 0.085f, cy + r * 0.175f)
    }
    drawPath(smile, color = EspressoDark, style = smileStroke)
}

private fun DrawScope.drawCuteMonkey(cx: Float, cy: Float, r: Float) {
    drawCircle(color = MonkeyFur, radius = r * 0.14f, center = Offset(cx - r * 0.34f, cy - r * 0.04f))
    drawCircle(color = MonkeyFur, radius = r * 0.14f, center = Offset(cx + r * 0.34f, cy - r * 0.04f))
    drawCircle(color = CreamShade, radius = r * 0.08f, center = Offset(cx - r * 0.34f, cy - r * 0.04f))
    drawCircle(color = CreamShade, radius = r * 0.08f, center = Offset(cx + r * 0.34f, cy - r * 0.04f))
    drawCircle(color = MonkeyFur, radius = r * 0.30f, center = Offset(cx, cy))
    drawCircle(color = CreamFur, radius = r * 0.17f, center = Offset(cx - r * 0.10f, cy - r * 0.04f))
    drawCircle(color = CreamFur, radius = r * 0.17f, center = Offset(cx + r * 0.10f, cy - r * 0.04f))
    drawOval(color = CreamFur, topLeft = Offset(cx - r * 0.23f, cy + r * 0.02f), size = Size(r * 0.46f, r * 0.26f))
    drawCircle(color = CheekPink.copy(alpha = 0.65f), radius = r * 0.055f, center = Offset(cx - r * 0.18f, cy + r * 0.11f))
    drawCircle(color = CheekPink.copy(alpha = 0.65f), radius = r * 0.055f, center = Offset(cx + r * 0.18f, cy + r * 0.11f))
    drawCircle(color = EspressoDark, radius = r * 0.052f, center = Offset(cx - r * 0.12f, cy - r * 0.02f))
    drawCircle(color = EspressoDark, radius = r * 0.052f, center = Offset(cx + r * 0.12f, cy - r * 0.02f))
    drawCircle(color = Color.White, radius = r * 0.02f, center = Offset(cx - r * 0.135f, cy - r * 0.035f))
    drawCircle(color = Color.White, radius = r * 0.02f, center = Offset(cx + r * 0.105f, cy - r * 0.035f))
    drawArc(
        color = EspressoDark,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.10f, cy + r * 0.09f),
        size = Size(r * 0.20f, r * 0.12f),
        style = Stroke(width = r * 0.028f, cap = StrokeCap.Round)
    )
    // Little collar & bell
    drawRoundRect(
        color = CollarRed,
        topLeft = Offset(cx - r * 0.22f, cy + r * 0.29f),
        size = Size(r * 0.44f, r * 0.085f),
        cornerRadius = CornerRadius(r * 0.04f, r * 0.04f)
    )
    drawCircle(color = BellGold, radius = r * 0.055f, center = Offset(cx, cy + r * 0.37f))
}

private fun DrawScope.drawCuteRooster(cx: Float, cy: Float, r: Float) {
    // Festive red comb
    drawCircle(color = RoosterComb, radius = r * 0.10f, center = Offset(cx - r * 0.11f, cy - r * 0.28f))
    drawCircle(color = RoosterComb, radius = r * 0.125f, center = Offset(cx, cy - r * 0.34f))
    drawCircle(color = RoosterComb, radius = r * 0.10f, center = Offset(cx + r * 0.11f, cy - r * 0.28f))
    // Plump white head/body
    drawCircle(color = CreamFur, radius = r * 0.29f, center = Offset(cx, cy + r * 0.02f))
    // Little golden wing tufts
    drawOval(color = HoneyHorn, topLeft = Offset(cx - r * 0.36f, cy + r * 0.06f), size = Size(r * 0.18f, r * 0.22f))
    drawOval(color = HoneyHorn, topLeft = Offset(cx + r * 0.18f, cy + r * 0.06f), size = Size(r * 0.18f, r * 0.22f))
    // Rosy cheeks
    drawOval(color = CheekPink.copy(alpha = 0.72f), topLeft = Offset(cx - r * 0.23f, cy + r * 0.05f), size = Size(r * 0.12f, r * 0.075f))
    drawOval(color = CheekPink.copy(alpha = 0.72f), topLeft = Offset(cx + r * 0.11f, cy + r * 0.05f), size = Size(r * 0.12f, r * 0.075f))
    // Eyes
    drawCircle(color = EspressoDark, radius = r * 0.05f, center = Offset(cx - r * 0.12f, cy - r * 0.02f))
    drawCircle(color = EspressoDark, radius = r * 0.05f, center = Offset(cx + r * 0.12f, cy - r * 0.02f))
    drawCircle(color = Color.White, radius = r * 0.02f, center = Offset(cx - r * 0.135f, cy - r * 0.035f))
    drawCircle(color = Color.White, radius = r * 0.02f, center = Offset(cx + r * 0.105f, cy - r * 0.035f))
    // Cute triangular golden beak
    val beak = Path().apply {
        moveTo(cx - r * 0.07f, cy + r * 0.05f)
        lineTo(cx + r * 0.07f, cy + r * 0.05f)
        lineTo(cx, cy + r * 0.16f)
        close()
    }
    drawPath(beak, color = HoneyHorn)
}

private fun DrawScope.drawCuteDog(cx: Float, cy: Float, r: Float) {
    // Floppy adorable ears
    drawOval(color = Color(0xFFBC7429), topLeft = Offset(cx - r * 0.44f, cy - r * 0.18f), size = Size(r * 0.22f, r * 0.36f))
    drawOval(color = Color(0xFFBC7429), topLeft = Offset(cx + r * 0.22f, cy - r * 0.18f), size = Size(r * 0.22f, r * 0.36f))
    // Golden puppy head
    drawOval(color = DogFur, topLeft = Offset(cx - r * 0.30f, cy - r * 0.24f), size = Size(r * 0.60f, r * 0.54f))
    // Cream muzzle patch
    drawOval(color = CreamFur, topLeft = Offset(cx - r * 0.20f, cy + r * 0.02f), size = Size(r * 0.40f, r * 0.26f))
    // Cute brow dots
    drawOval(color = CreamFur, topLeft = Offset(cx - r * 0.18f, cy - r * 0.16f), size = Size(r * 0.09f, r * 0.06f))
    drawOval(color = CreamFur, topLeft = Offset(cx + r * 0.09f, cy - r * 0.16f), size = Size(r * 0.09f, r * 0.06f))
    // Eyes
    drawCircle(color = EspressoDark, radius = r * 0.054f, center = Offset(cx - r * 0.13f, cy - r * 0.04f))
    drawCircle(color = EspressoDark, radius = r * 0.054f, center = Offset(cx + r * 0.13f, cy - r * 0.04f))
    drawCircle(color = Color.White, radius = r * 0.021f, center = Offset(cx - r * 0.145f, cy - r * 0.055f))
    drawCircle(color = Color.White, radius = r * 0.021f, center = Offset(cx + r * 0.115f, cy - r * 0.055f))
    // Nose & happy tongue
    drawOval(color = EspressoDark, topLeft = Offset(cx - r * 0.065f, cy + r * 0.06f), size = Size(r * 0.13f, r * 0.08f))
    drawOval(color = CheekPink, topLeft = Offset(cx - r * 0.045f, cy + r * 0.17f), size = Size(r * 0.09f, r * 0.08f))
    drawRoundRect(
        color = CollarRed,
        topLeft = Offset(cx - r * 0.24f, cy + r * 0.30f),
        size = Size(r * 0.48f, r * 0.09f),
        cornerRadius = CornerRadius(r * 0.045f, r * 0.045f)
    )
    drawCircle(color = BellGold, radius = r * 0.06f, center = Offset(cx, cy + r * 0.39f))
}
