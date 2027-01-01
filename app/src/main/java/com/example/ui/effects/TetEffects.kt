package com.example.ui.effects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.model.BlossomStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private val PeachPetalLight = Color(0xFFFFB8CE)
private val PeachPetalDeep = Color(0xFFF3759B)
private val PeachStamen = Color(0xFFFFE082)

private val ApricotPetalLight = Color(0xFFFFEA70)
private val ApricotPetalDeep = Color(0xFFF5B71A)
private val ApricotStamen = Color(0xFFD9680B)

private val LanternCrimsonBright = Color(0xFFE02B2B)
private val LanternCrimsonDeep = Color(0xFF8C0D12)
private val LanternGlow = Color(0xFFFFC14D)
private val LanternGoldCap = Color(0xFFF6C65B)

private val FireworkColors = listOf(
    Color(0xFFFFD54F), // Gold
    Color(0xFFFF5252), // Crimson Red
    Color(0xFFFF80AB), // Peach Pink
    Color(0xFF69F0AE), // Spring Mint
    Color(0xFF40C4FF), // Sky Cyan
    Color(0xFFFFAB40), // Tangerine
    Color(0xFFE040FB)  // Orchid
)

private class BlossomParticle(
    var xNorm: Float,
    var yNorm: Float,
    var speedY: Float,
    var swayAmp: Float,
    var swayFreq: Float,
    var phase: Float,
    var rotationDeg: Float,
    var rotationSpeed: Float,
    var scale: Float,
    var depth: Int, // 0 = far, 1 = mid, 2 = near
    var isApricot: Boolean
)

/**
 * Multi-layer parallax falling peach (Bắc) and apricot (Nam) blossoms.
 * Uses gentle motion and low alpha so text & countdown numbers remain crisp.
 * Pauses cleanly in background via repeatOnLifecycle(STARTED).
 */
@Composable
fun FallingBlossomsLayer(
    style: BlossomStyle,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val lifecycleOwner = LocalLifecycleOwner.current
    var frameTick by remember { mutableLongStateOf(0L) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    val particles = remember(style) {
        val rng = Random(2027)
        List(30) { index ->
            val depth = when {
                index < 12 -> 0
                index < 23 -> 1
                else -> 2
            }
            val isApricot = when (style) {
                BlossomStyle.PEACH -> false
                BlossomStyle.APRICOT -> true
                BlossomStyle.BOTH -> index % 2 == 0
            }
            BlossomParticle(
                xNorm = rng.nextFloat(),
                yNorm = rng.nextFloat(),
                speedY = when (depth) {
                    0 -> 0.026f + rng.nextFloat() * 0.015f
                    1 -> 0.042f + rng.nextFloat() * 0.020f
                    else -> 0.064f + rng.nextFloat() * 0.026f
                },
                swayAmp = 0.012f + depth * 0.008f + rng.nextFloat() * 0.012f,
                swayFreq = 0.7f + rng.nextFloat() * 0.9f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                rotationDeg = rng.nextFloat() * 360f,
                rotationSpeed = (if (rng.nextBoolean()) 1f else -1f) * (20f + rng.nextFloat() * 48f),
                scale = when (depth) {
                    0 -> 0.55f + rng.nextFloat() * 0.2f
                    1 -> 0.85f + rng.nextFloat() * 0.25f
                    else -> 1.15f + rng.nextFloat() * 0.25f
                },
                depth = depth,
                isApricot = isApricot
            )
        }
    }

    LaunchedEffect(lifecycleOwner, particles) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { nanos ->
                    if (lastNanos != 0L) {
                        val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        elapsedSec += dt
                        for (p in particles) {
                            p.yNorm += p.speedY * dt
                            p.rotationDeg = (p.rotationDeg + p.rotationSpeed * dt) % 360f
                            if (p.yNorm > 1.08f) {
                                p.yNorm = -0.08f
                                p.xNorm = Random.nextFloat()
                            }
                        }
                        frameTick++
                    }
                    lastNanos = nanos
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Read frameTick to trigger smooth 60fps Canvas redraw
        if (frameTick < 0L) return@Canvas
        val w = size.width
        val h = size.height

        for (p in particles) {
            val windX = sin(elapsedSec * p.swayFreq + p.phase) * p.swayAmp * w
            val x = p.xNorm * w + windX
            val y = p.yNorm * h
            val baseRadius = 11.5f * p.scale * (size.minDimension / 1080f).coerceIn(0.85f, 1.35f)
            val alpha = when (p.depth) {
                0 -> 0.34f
                1 -> 0.56f
                else -> 0.72f
            }
            drawBlossomFlower(
                center = Offset(x, y),
                radius = baseRadius,
                rotationDeg = p.rotationDeg,
                isApricot = p.isApricot,
                alpha = alpha
            )
        }
    }
}

private fun DrawScope.drawBlossomFlower(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    isApricot: Boolean,
    alpha: Float
) {
    val lightColor = (if (isApricot) ApricotPetalLight else PeachPetalLight).copy(alpha = alpha)
    val deepColor = (if (isApricot) ApricotPetalDeep else PeachPetalDeep).copy(alpha = alpha * 0.9f)
    val stamenColor = (if (isApricot) ApricotStamen else PeachStamen).copy(alpha = alpha)

    rotate(degrees = rotationDeg, pivot = center) {
        for (i in 0 until 5) {
            val angle = i * (2.0 * PI / 5.0)
            val px = center.x + (cos(angle) * radius * 0.56f).toFloat()
            val py = center.y + (sin(angle) * radius * 0.56f).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lightColor, deepColor),
                    center = Offset(px, py),
                    radius = radius * 0.55f
                ),
                radius = radius * 0.48f,
                center = Offset(px, py)
            )
        }
        drawCircle(
            color = stamenColor,
            radius = radius * 0.22f,
            center = center
        )
    }
}

/**
 * Pair of glowing traditional Vietnamese red lanterns swaying gently in the upper corners.
 */
@Composable
fun SwayingLanternsOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val lifecycleOwner = LocalLifecycleOwner.current
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { nanos ->
                    if (lastNanos != 0L) {
                        val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        elapsedSec += dt
                    }
                    lastNanos = nanos
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val lanternScale = (w / 1080f).coerceIn(0.68f, 1.15f)
        val bodyW = 64f * lanternScale
        val bodyH = 78f * lanternScale
        val cordH = 195f * lanternScale
        val glowPulse = 0.88f + 0.12f * sin(elapsedSec * 2.2f)

        val leftAngle = sin(elapsedSec * 1.15f) * 4.5f
        val rightAngle = sin(elapsedSec * 1.05f + 1.8f) * 4.9f
        val leftTasselLag = sin(elapsedSec * 1.15f - 0.8f) * 6.5f
        val rightTasselLag = sin(elapsedSec * 1.05f + 1.0f) * 6.5f

        drawLantern(
            anchor = Offset(w * 0.095f, -6f),
            cordLength = cordH,
            bodyW = bodyW,
            bodyH = bodyH,
            angleDeg = leftAngle,
            tasselExtraDeg = leftTasselLag,
            glowPulse = glowPulse
        )
        drawLantern(
            anchor = Offset(w * 0.905f, -6f),
            cordLength = cordH * 0.88f,
            bodyW = bodyW * 0.92f,
            bodyH = bodyH * 0.92f,
            angleDeg = rightAngle,
            tasselExtraDeg = rightTasselLag,
            glowPulse = glowPulse
        )
    }
}

private fun DrawScope.drawLantern(
    anchor: Offset,
    cordLength: Float,
    bodyW: Float,
    bodyH: Float,
    angleDeg: Float,
    tasselExtraDeg: Float,
    glowPulse: Float
) {
    rotate(degrees = angleDeg, pivot = anchor) {
        val topCapY = anchor.y + cordLength
        val bodyCenter = Offset(anchor.x, topCapY + bodyH * 0.54f)

        // Warm outer ambient glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LanternGlow.copy(alpha = 0.34f * glowPulse),
                    LanternCrimsonBright.copy(alpha = 0.14f * glowPulse),
                    Color.Transparent
                ),
                center = bodyCenter,
                radius = bodyW * 2.15f
            ),
            radius = bodyW * 2.15f,
            center = bodyCenter
        )

        // Golden hanging cord
        drawLine(
            color = LanternGoldCap,
            start = anchor,
            end = Offset(anchor.x, topCapY),
            strokeWidth = 2.8f,
            cap = StrokeCap.Round
        )

        // Glowing crimson silk lantern body
        val bodyTopLeft = Offset(anchor.x - bodyW * 0.5f, topCapY + bodyH * 0.04f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF8A47).copy(alpha = 0.96f),
                    LanternCrimsonBright,
                    LanternCrimsonDeep
                ),
                center = Offset(bodyCenter.x, bodyCenter.y),
                radius = bodyH * 0.62f
            ),
            topLeft = bodyTopLeft,
            size = Size(bodyW, bodyH)
        )

        // Silk vertical ribs
        val ribStroke = Stroke(width = 1.6f)
        drawOval(
            color = LanternGoldCap.copy(alpha = 0.38f),
            topLeft = Offset(anchor.x - bodyW * 0.27f, bodyTopLeft.y + 1f),
            size = Size(bodyW * 0.54f, bodyH - 2f),
            style = ribStroke
        )
        drawLine(
            color = LanternGoldCap.copy(alpha = 0.35f),
            start = Offset(anchor.x, bodyTopLeft.y),
            end = Offset(anchor.x, bodyTopLeft.y + bodyH),
            strokeWidth = 1.5f
        )

        // Gold top and bottom embossed caps
        val capW = bodyW * 0.44f
        val capH = bodyH * 0.12f
        drawRoundRect(
            color = LanternGoldCap,
            topLeft = Offset(anchor.x - capW * 0.5f, topCapY - capH * 0.2f),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        val bottomCapY = bodyTopLeft.y + bodyH - capH * 0.45f
        drawRoundRect(
            color = LanternGoldCap,
            topLeft = Offset(anchor.x - capW * 0.5f, bottomCapY),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Swaying silk tassel with secondary lag
        val tasselAnchor = Offset(anchor.x, bottomCapY + capH)
        rotate(degrees = tasselExtraDeg, pivot = tasselAnchor) {
            val tasselLen = bodyH * 0.48f
            drawLine(
                color = LanternGoldCap,
                start = tasselAnchor,
                end = Offset(tasselAnchor.x, tasselAnchor.y + tasselLen * 0.22f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = LanternGoldCap,
                radius = bodyW * 0.08f,
                center = Offset(tasselAnchor.x, tasselAnchor.y + tasselLen * 0.25f)
            )
            val fringeOffsets = listOf(-0.08f, -0.04f, 0f, 0.04f, 0.08f)
            for (fx in fringeOffsets) {
                drawLine(
                    color = LanternCrimsonBright,
                    start = Offset(tasselAnchor.x + bodyW * fx * 0.6f, tasselAnchor.y + tasselLen * 0.28f),
                    end = Offset(tasselAnchor.x + bodyW * fx * 1.15f, tasselAnchor.y + tasselLen),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private class FireworkSpark(
    var x: Float,
    var y: Float,
    var prevX: Float,
    var prevY: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    val radius: Float
)

private class FireworkBurstFlash(
    val x: Float,
    val y: Float,
    val color: Color,
    var age: Float = 0f,
    val duration: Float = 0.28f
)

class FireworksController {
    internal val pendingSpawns = mutableStateListOf<Offset>()

    fun spawnAt(offset: Offset) {
        if (pendingSpawns.size < 12) {
            pendingSpawns.add(offset)
        }
    }
}

@Composable
fun rememberFireworksController(): FireworksController = remember { FireworksController() }

/**
 * Passive touch modifier that spawns a firework on any tap anywhere on the screen
 * without consuming events, so buttons, switches, and scrolling keep working naturally.
 */
fun Modifier.passiveFireworkTap(
    enabled: Boolean,
    controller: FireworksController
): Modifier = if (!enabled) {
    this
} else {
    this.pointerInput(controller) {
        awaitPointerEventScope {
            var downPos: Offset? = null
            var downTime = 0L
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull() ?: continue
                if (change.pressed && !change.previousPressed) {
                    downPos = change.position
                    downTime = System.currentTimeMillis()
                } else if (!change.pressed && change.previousPressed) {
                    val start = downPos
                    val elapsed = System.currentTimeMillis() - downTime
                    if (start != null && elapsed < 260L) {
                        val dist = hypot(change.position.x - start.x, change.position.y - start.y)
                        if (dist < 28f) {
                            controller.spawnAt(change.position)
                        }
                    }
                    downPos = null
                }
            }
        }
    }
}

/**
 * Smooth 60fps multi-color particle fireworks canvas with bright spark trails.
 * Also auto-launches gentle bursts during New Year's Eve / Holiday mode.
 */
@Composable
fun FireworksLayer(
    controller: FireworksController,
    enabled: Boolean,
    autoCelebrate: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val lifecycleOwner = LocalLifecycleOwner.current
    var frameTick by remember { mutableLongStateOf(0L) }
    val sparks = remember { ArrayList<FireworkSpark>(320) }
    val flashes = remember { ArrayList<FireworkBurstFlash>(16) }
    var lastSize by remember { androidx.compose.runtime.mutableStateOf(Size.Zero) }

    fun emitBurst(origin: Offset) {
        val baseColor = FireworkColors[Random.nextInt(FireworkColors.size)]
        val accentColor = FireworkColors[Random.nextInt(FireworkColors.size)]
        flashes.add(FireworkBurstFlash(origin.x, origin.y, baseColor))

        val sparkCount = 34
        for (i in 0 until sparkCount) {
            val angle = (i.toFloat() / sparkCount) * (2f * PI.toFloat()) + (Random.nextFloat() - 0.5f) * 0.2f
            val speed = 130f + Random.nextFloat() * 340f
            val color = if (i % 3 == 0) accentColor else if (i % 5 == 0) Color.White else baseColor
            sparks.add(
                FireworkSpark(
                    x = origin.x,
                    y = origin.y,
                    prevX = origin.x,
                    prevY = origin.y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 40f,
                    life = 0f,
                    maxLife = 0.72f + Random.nextFloat() * 0.52f,
                    color = color,
                    radius = 2.6f + Random.nextFloat() * 3.0f
                )
            )
        }
        // Keep spark budget bounded for steady 60fps
        while (sparks.size > 300) {
            sparks.removeAt(0)
        }
    }

    LaunchedEffect(lifecycleOwner, autoCelebrate) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastNanos = 0L
            var autoTimer = 0.2f
            while (true) {
                withFrameNanos { nanos ->
                    if (lastNanos != 0L) {
                        val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)

                        while (controller.pendingSpawns.isNotEmpty()) {
                            emitBurst(controller.pendingSpawns.removeAt(0))
                        }

                        if (autoCelebrate && lastSize.width > 0f && lastSize.height > 0f) {
                            autoTimer -= dt
                            if (autoTimer <= 0f) {
                                val rx = lastSize.width * (0.18f + Random.nextFloat() * 0.64f)
                                val ry = lastSize.height * (0.14f + Random.nextFloat() * 0.36f)
                                emitBurst(Offset(rx, ry))
                                autoTimer = 0.85f + Random.nextFloat() * 0.55f
                            }
                        }

                        if (sparks.isNotEmpty() || flashes.isNotEmpty()) {
                            val drag = 0.965f
                            val gravity = 280f
                            val sparkIter = sparks.iterator()
                            while (sparkIter.hasNext()) {
                                val s = sparkIter.next()
                                s.prevX = s.x
                                s.prevY = s.y
                                s.vx *= drag
                                s.vy = s.vy * drag + gravity * dt
                                s.x += s.vx * dt
                                s.y += s.vy * dt
                                s.life += dt
                                if (s.life >= s.maxLife) {
                                    sparkIter.remove()
                                }
                            }
                            val flashIter = flashes.iterator()
                            while (flashIter.hasNext()) {
                                val f = flashIter.next()
                                f.age += dt
                                if (f.age >= f.duration) {
                                    flashIter.remove()
                                }
                            }
                            frameTick++
                        }
                    }
                    lastNanos = nanos
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        lastSize = size
        if (frameTick < 0L) return@Canvas

        // Soft glowing burst flashes at tap point
        for (f in flashes) {
            val t = (f.age / f.duration).coerceIn(0f, 1f)
            val rad = 18f + 95f * t
            val alpha = (1f - t) * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = alpha), f.color.copy(alpha = alpha * 0.5f), Color.Transparent),
                    center = Offset(f.x, f.y),
                    radius = rad
                ),
                radius = rad,
                center = Offset(f.x, f.y)
            )
        }

        // Luminous ember trails + crisp glowing spark tips
        for (s in sparks) {
            val t = (s.life / s.maxLife).coerceIn(0f, 1f)
            val alpha = (1f - t * t).coerceIn(0f, 1f)
            val tailX = s.x - s.vx * 0.055f
            val tailY = s.y - s.vy * 0.055f
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        s.color.copy(alpha = alpha * 0.9f)
                    ),
                    start = Offset(tailX, tailY),
                    end = Offset(s.x, s.y)
                ),
                start = Offset(tailX, tailY),
                end = Offset(s.x, s.y),
                strokeWidth = (s.radius * 1.15f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.92f),
                radius = (s.radius * (1f - t * 0.5f)).coerceAtLeast(1.2f),
                center = Offset(s.x, s.y)
            )
        }
    }
}
