package com.example

import com.example.data.CountdownRepository
import com.example.data.TetCalendar
import com.example.model.TetPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TetCalendarTest {

    private fun vietnamMillis(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0, second: Int = 0): Long {
        return Calendar.getInstance(TetCalendar.vietnamTimeZone).apply {
            clear()
            set(year, month - 1, day, hour, minute, second)
        }.timeInMillis
    }

    @Test
    fun findsTet2027BeforeHolidayEnds() {
        val now = vietnamMillis(2027, 1, 1, 12, 0, 0)
        val upcoming = TetCalendar.findUpcomingTet(now)
        assertEquals(2027, upcoming.year)
        val remaining = TetCalendar.calculateRemaining(now, TetCalendar.tetStartMillis(upcoming))
        assertEquals(35L, remaining.days)
        assertEquals(12L, remaining.hours)
        assertEquals(0L, remaining.minutes)
        assertEquals(0L, remaining.seconds)
    }

    @Test
    fun triggersNewYearsEveAroundMidnight() {
        val twoMinutesBefore = vietnamMillis(2027, 2, 5, 23, 58, 0)
        val (phaseBefore, _) = TetCalendar.determinePhase(twoMinutesBefore, TetCalendar.supportedYears[0])
        assertEquals(TetPhase.NEW_YEARS_EVE, phaseBefore)

        val thirtyMinutesAfter = vietnamMillis(2027, 2, 6, 0, 30, 0)
        val (phaseAfter, dayNum) = TetCalendar.determinePhase(thirtyMinutesAfter, TetCalendar.supportedYears[0])
        assertEquals(TetPhase.NEW_YEARS_EVE, phaseAfter)
        assertEquals(1, dayNum)
    }

    @Test
    fun autoSwitchesTo2028AfterMung3Ends() {
        // Mùng 3 of Tet 2027 is Feb 8; Mùng 4 is Feb 9 00:00 ICT
        val duringMung3 = vietnamMillis(2027, 2, 8, 23, 59, 59)
        assertEquals(2027, TetCalendar.findUpcomingTet(duringMung3).year)

        val mung4Start = vietnamMillis(2027, 2, 9, 0, 0, 0)
        val nextTet = TetCalendar.findUpcomingTet(mung4Start)
        assertEquals(2028, nextTet.year)
        assertEquals(1, nextTet.monthOneBased)
        assertEquals(26, nextTet.dayOfMonth)
    }

    @Test
    fun evePreviewOverridesPhaseAndZeroesClock() {
        val repo = CountdownRepository()
        val now = vietnamMillis(2027, 1, 1, 10, 0, 0)
        val state = repo.computeState(now, selectedPreviewYear = null, evePreviewEnabled = true)
        assertEquals(TetPhase.NEW_YEARS_EVE, state.phase)
        assertEquals(0L, state.days)
        assertEquals(0L, state.hours)
        assertEquals(0L, state.minutes)
        assertEquals(0L, state.seconds)
        assertTrue(state.isEvePreviewEnabled)
    }
}
