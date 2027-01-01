package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalTetAccentPalette = staticCompositionLocalOf { Goat2027Palette }

private val TetShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun TetCountdownTheme(
    accentPalette: TetAccentPalette = Goat2027Palette,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentPalette.primaryGold,
        onPrimary = LacquerNight,
        primaryContainer = LacquerDeep,
        onPrimaryContainer = accentPalette.highlightGold,
        secondary = accentPalette.secondaryAccent,
        onSecondary = LacquerNight,
        secondaryContainer = GlassCrimsonSurface,
        onSecondaryContainer = WarmIvory,
        tertiary = FestiveScarlet,
        onTertiary = WarmIvory,
        background = accentPalette.backgroundTop,
        onBackground = WarmIvory,
        surface = accentPalette.backgroundMid,
        onSurface = WarmIvory,
        surfaceVariant = LacquerDeep,
        onSurfaceVariant = SoftCream,
        outline = GlassBorderGold,
        outlineVariant = GlassBorderSubtle
    )

    CompositionLocalProvider(LocalTetAccentPalette provides accentPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TetTypography,
            shapes = TetShapes,
            content = content
        )
    }
}
