package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalTetAccentPalette
import com.example.ui.theme.WarmIvory

/**
 * Clean frosted glass countdown card with bold fixed-width Be Vietnam Pro digits.
 * Zero center crease lines or dots cutting across numbers.
 * Plays a crisp 3D card flip ONLY when the displayed value actually changes.
 */
@Composable
fun FlipClockCard(
    valueText: String,
    unitLabel: String,
    contentDescription: String,
    digitStyle: TextStyle,
    cardHeight: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalTetAccentPalette.current
    val density = LocalDensity.current
    val cameraDistance = remember(density) { 12f * density.density }

    var displayedText by remember { mutableStateOf(valueText) }
    val flipAnim = remember { Animatable(1f) }

    LaunchedEffect(valueText) {
        if (valueText != displayedText) {
            flipAnim.snapTo(0f)
            // First half: tilt current value away to edge-on (-90°)
            flipAnim.animateTo(
                targetValue = 0.5f,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
            // Swap numeral cleanly while invisible at edge-on angle
            displayedText = valueText
            // Second half: unfold new value from 90° -> 0°
            flipAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            )
        }
    }

    val p = flipAnim.value
    val rotationAngle = when {
        p >= 1f -> 0f
        p < 0.5f -> -180f * p       // 0 -> -90
        else -> 180f * (1f - p)     // 90 -> 0
    }
    val subtleScale = when {
        p >= 1f -> 1f
        p < 0.5f -> 1f - 0.04f * (p * 2f)
        else -> 1f - 0.04f * ((1f - p) * 2f)
    }

    val cardShape = RoundedCornerShape(24.dp)
    val glassBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0x52FFF5E0),
            Color(0x366B0C16),
            Color(0x552E050A)
        )
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            palette.highlightGold.copy(alpha = 0.78f),
            palette.primaryGold.copy(alpha = 0.28f),
            palette.primaryGold.copy(alpha = 0.52f)
        )
    )

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            this.contentDescription = contentDescription
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .shadow(
                    elevation = 10.dp,
                    shape = cardShape,
                    ambientColor = palette.backgroundTop,
                    spotColor = palette.primaryGold.copy(alpha = 0.28f)
                )
                .graphicsLayer {
                    rotationX = rotationAngle
                    scaleX = subtleScale
                    scaleY = subtleScale
                    this.cameraDistance = cameraDistance
                }
                .clip(cardShape)
                .background(glassBrush)
                .border(width = 1.25.dp, brush = rimBrush, shape = cardShape),
            contentAlignment = Alignment.Center
        ) {
            // Subtle top specular sheen strictly above text area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight * 0.42f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x22FFFFFF),
                                Color.Transparent
                            )
                        )
                    )
            )

            Text(
                text = displayedText,
                style = digitStyle,
                color = WarmIvory,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = unitLabel,
            style = MaterialTheme.typography.labelMedium,
            color = palette.highlightGold.copy(alpha = 0.94f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
