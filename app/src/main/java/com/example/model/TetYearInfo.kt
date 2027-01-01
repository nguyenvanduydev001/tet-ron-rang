package com.example.model

import androidx.annotation.StringRes
import com.example.ui.theme.TetAccentPalette

enum class ZodiacAnimal {
    GOAT,
    MONKEY,
    ROOSTER,
    DOG
}

data class TetYearInfo(
    val year: Int,
    val monthOneBased: Int,
    val dayOfMonth: Int,
    val animal: ZodiacAnimal,
    @StringRes val canChiRes: Int,
    @StringRes val zodiacNameRes: Int,
    @StringRes val zodiacShortRes: Int,
    @StringRes val wishRes: Int,
    @StringRes val displayDateRes: Int,
    val palette: TetAccentPalette
)
