package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Vietnamese Lacquer Red & Imperial Gold palette
val LacquerNight = Color(0xFF210407)
val LacquerDeep = Color(0xFF3E070D)
val LacquerCrimson = Color(0xFF6E0C15)
val ImperialVermilion = Color(0xFFA6171E)
val FestiveScarlet = Color(0xFFC8232B)

val LanternGold = Color(0xFFF6C65B)
val ImperialGold = Color(0xFFD99B26)
val PaleGold = Color(0xFFFFE6A3)
val DeepBronze = Color(0xFF8A5E14)
val WarmIvory = Color(0xFFFFF7E6)
val SoftCream = Color(0xFFF3DEC0)
val MutedRose = Color(0xFFD9A3A0)

// Glassmorphism surface tokens
val GlassFillTop = Color(0x38FFFFFF)
val GlassFillBottom = Color(0x16FFFFFF)
val GlassCrimsonSurface = Color(0x6641070C)
val GlassCardBase = Color(0x9935060A)
val GlassBorderGold = Color(0x88F6C65B)
val GlassBorderSubtle = Color(0x40FFE6A3)
val FlipUpperShade = Color(0x40FFFFFF)
val FlipLowerShade = Color(0x35000000)

// Per-year zodiac accent palettes
data class TetAccentPalette(
    val backgroundTop: Color,
    val backgroundMid: Color,
    val backgroundBottom: Color,
    val primaryGold: Color,
    val highlightGold: Color,
    val secondaryAccent: Color,
    val glowTint: Color
)

val Goat2027Palette = TetAccentPalette(
    backgroundTop = Color(0xFF2B0509),
    backgroundMid = Color(0xFF6B0B14),
    backgroundBottom = Color(0xFF9C1620),
    primaryGold = Color(0xFFF6C65B),
    highlightGold = Color(0xFFFFE8AD),
    secondaryAccent = Color(0xFFD99B26),
    glowTint = Color(0xFFFFB74D)
)

val Monkey2028Palette = TetAccentPalette(
    backgroundTop = Color(0xFF260608),
    backgroundMid = Color(0xFF69120D),
    backgroundBottom = Color(0xFF9E2514),
    primaryGold = Color(0xFFFFC14D),
    highlightGold = Color(0xFFFFE9B8),
    secondaryAccent = Color(0xFFE07A1F),
    glowTint = Color(0xFFFF9800)
)

val Rooster2029Palette = TetAccentPalette(
    backgroundTop = Color(0xFF2F0610),
    backgroundMid = Color(0xFF700D22),
    backgroundBottom = Color(0xFFA81D38),
    primaryGold = Color(0xFFF8CF69),
    highlightGold = Color(0xFFFFF0C7),
    secondaryAccent = Color(0xFFF29CB0),
    glowTint = Color(0xFFFF8AA5)
)

val Dog2030Palette = TetAccentPalette(
    backgroundTop = Color(0xFF240705),
    backgroundMid = Color(0xFF5E120C),
    backgroundBottom = Color(0xFF8C1D14),
    primaryGold = Color(0xFFEDC25A),
    highlightGold = Color(0xFFFFE4A0),
    secondaryAccent = Color(0xFFC98B28),
    glowTint = Color(0xFFE5A93C)
)
