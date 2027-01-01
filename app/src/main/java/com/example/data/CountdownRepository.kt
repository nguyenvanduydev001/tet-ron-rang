package com.example.data

import com.example.model.CountdownState
import com.example.model.TetPhase
import com.example.model.TetYearInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class CountdownRepository(
    private val nowProvider: () -> Long = { System.currentTimeMillis() }
) {
    /**
     * Emits the current Vietnam wall-clock time aligned tightly to second boundaries.
     */
    fun observeEpochMillis(): Flow<Long> = flow {
        while (true) {
            val now = nowProvider()
            emit(now)
            val delayToNextSecond = (1000L - (now % 1000L)).coerceIn(50L, 1000L)
            delay(delayToNextSecond)
        }
    }

    fun computeState(
        nowMillis: Long,
        selectedPreviewYear: Int?,
        evePreviewEnabled: Boolean
    ): CountdownState {
        val upcomingAuto = TetCalendar.findUpcomingTet(nowMillis)
        val previewInfo: TetYearInfo? = selectedPreviewYear?.let { year ->
            TetCalendar.supportedYears.firstOrNull { it.year == year }
        }
        val targetInfo = previewInfo ?: upcomingAuto
        val targetStart = TetCalendar.tetStartMillis(targetInfo)
        val isPreviewing = previewInfo != null && previewInfo.year != upcomingAuto.year

        val (naturalPhase, naturalHolidayDay) = TetCalendar.determinePhase(nowMillis, targetInfo)
        val effectivePhase = if (evePreviewEnabled) TetPhase.NEW_YEARS_EVE else naturalPhase
        val effectiveHolidayDay = if (evePreviewEnabled) 1 else naturalHolidayDay

        val remaining = if (effectivePhase == TetPhase.NEW_YEARS_EVE && evePreviewEnabled) {
            TetCalendar.RemainingParts(0L, 0L, 0L, 0L)
        } else {
            TetCalendar.calculateRemaining(nowMillis, targetStart)
        }

        val cycleStart = TetCalendar.previousCycleStartMillis(targetInfo)
        val cycleSpan = (targetStart - cycleStart).coerceAtLeast(1L)
        val rawProgress = if (effectivePhase == TetPhase.NEW_YEARS_EVE && evePreviewEnabled) {
            1f
        } else {
            ((nowMillis - cycleStart).toFloat() / cycleSpan.toFloat()).coerceIn(0f, 1f)
        }

        return CountdownState(
            targetInfo = targetInfo,
            upcomingAutoInfo = upcomingAuto,
            days = remaining.days,
            hours = remaining.hours,
            minutes = remaining.minutes,
            seconds = remaining.seconds,
            progressFraction = rawProgress,
            phase = effectivePhase,
            holidayDayNumber = effectiveHolidayDay,
            vietnamTimeFormatted = TetCalendar.formatVietnamClock(nowMillis),
            isPreviewingYear = isPreviewing,
            isEvePreviewEnabled = evePreviewEnabled,
            nextAfterTargetInfo = TetCalendar.findNextAfter(targetInfo)
        )
    }
}
