package com.example.model

enum class TetPhase {
    COUNTDOWN,
    NEW_YEARS_EVE,
    TET_HOLIDAY
}

data class CountdownState(
    val targetInfo: TetYearInfo,
    val upcomingAutoInfo: TetYearInfo,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val progressFraction: Float,
    val phase: TetPhase,
    val holidayDayNumber: Int,
    val vietnamTimeFormatted: String,
    val isPreviewingYear: Boolean,
    val isEvePreviewEnabled: Boolean,
    val nextAfterTargetInfo: TetYearInfo?
)
