package com.example.data

import com.example.R
import com.example.model.TetPhase
import com.example.model.TetYearInfo
import com.example.model.ZodiacAnimal
import com.example.ui.theme.Dog2030Palette
import com.example.ui.theme.Goat2027Palette
import com.example.ui.theme.Monkey2028Palette
import com.example.ui.theme.Rooster2029Palette
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object TetCalendar {
    const val VIETNAM_TIMEZONE_ID = "Asia/Ho_Chi_Minh"
    const val DAY_MILLIS = 86_400_000L
    private const val HOUR_MILLIS = 3_600_000L
    private const val MINUTE_MILLIS = 60_000L
    private const val HOLIDAY_DAYS = 3L
    private const val EVE_LEAD_MILLIS = 10L * MINUTE_MILLIS
    private const val EVE_CELEBRATION_MILLIS = 2L * HOUR_MILLIS

    val vietnamTimeZone: TimeZone = TimeZone.getTimeZone(VIETNAM_TIMEZONE_ID)

    val supportedYears: List<TetYearInfo> = listOf(
        TetYearInfo(
            year = 2027,
            monthOneBased = 2,
            dayOfMonth = 6,
            animal = ZodiacAnimal.GOAT,
            canChiRes = R.string.can_chi_2027,
            zodiacNameRes = R.string.zodiac_2027,
            zodiacShortRes = R.string.zodiac_short_2027,
            wishRes = R.string.zodiac_wish_2027,
            displayDateRes = R.string.tet_date_display_2027,
            palette = Goat2027Palette
        ),
        TetYearInfo(
            year = 2028,
            monthOneBased = 1,
            dayOfMonth = 26,
            animal = ZodiacAnimal.MONKEY,
            canChiRes = R.string.can_chi_2028,
            zodiacNameRes = R.string.zodiac_2028,
            zodiacShortRes = R.string.zodiac_short_2028,
            wishRes = R.string.zodiac_wish_2028,
            displayDateRes = R.string.tet_date_display_2028,
            palette = Monkey2028Palette
        ),
        TetYearInfo(
            year = 2029,
            monthOneBased = 2,
            dayOfMonth = 13,
            animal = ZodiacAnimal.ROOSTER,
            canChiRes = R.string.can_chi_2029,
            zodiacNameRes = R.string.zodiac_2029,
            zodiacShortRes = R.string.zodiac_short_2029,
            wishRes = R.string.zodiac_wish_2029,
            displayDateRes = R.string.tet_date_display_2029,
            palette = Rooster2029Palette
        ),
        TetYearInfo(
            year = 2030,
            monthOneBased = 2,
            dayOfMonth = 3,
            animal = ZodiacAnimal.DOG,
            canChiRes = R.string.can_chi_2030,
            zodiacNameRes = R.string.zodiac_2030,
            zodiacShortRes = R.string.zodiac_short_2030,
            wishRes = R.string.zodiac_wish_2030,
            displayDateRes = R.string.tet_date_display_2030,
            palette = Dog2030Palette
        )
    )

    // Previous Lunar New Year (2026-02-17) used to compute exact year-progress for Tet 2027
    private val previous2026TetStartMillis: Long by lazy {
        dateStartMillis(2026, 2, 17)
    }

    fun tetStartMillis(info: TetYearInfo): Long =
        dateStartMillis(info.year, info.monthOneBased, info.dayOfMonth)

    fun dateStartMillis(year: Int, monthOneBased: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance(vietnamTimeZone).apply {
            clear()
            set(year, monthOneBased - 1, dayOfMonth, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Returns the current active or next upcoming Tet year automatically switching
     * after the 3-day holiday period (Mung 1 - Mung 3) ends in Asia/Ho_Chi_Minh.
     */
    fun findUpcomingTet(nowMillis: Long): TetYearInfo {
        for (info in supportedYears) {
            val holidayEndMillis = tetStartMillis(info) + HOLIDAY_DAYS * DAY_MILLIS
            if (nowMillis < holidayEndMillis) {
                return info
            }
        }
        return supportedYears.last()
    }

    fun findNextAfter(info: TetYearInfo): TetYearInfo? {
        val index = supportedYears.indexOfFirst { it.year == info.year }
        return if (index in 0 until supportedYears.lastIndex) supportedYears[index + 1] else null
    }

    fun previousCycleStartMillis(info: TetYearInfo): Long {
        val index = supportedYears.indexOfFirst { it.year == info.year }
        return if (index > 0) {
            tetStartMillis(supportedYears[index - 1])
        } else {
            previous2026TetStartMillis
        }
    }

    fun determinePhase(nowMillis: Long, info: TetYearInfo): Pair<TetPhase, Int> {
        val start = tetStartMillis(info)
        val holidayEnd = start + HOLIDAY_DAYS * DAY_MILLIS
        return when {
            nowMillis < start - EVE_LEAD_MILLIS -> TetPhase.COUNTDOWN to 0
            nowMillis < start + EVE_CELEBRATION_MILLIS -> TetPhase.NEW_YEARS_EVE to 1
            nowMillis < holidayEnd -> {
                val dayIndex = ((nowMillis - start) / DAY_MILLIS).toInt() + 1
                TetPhase.TET_HOLIDAY to dayIndex.coerceIn(1, HOLIDAY_DAYS.toInt())
            }
            else -> TetPhase.TET_HOLIDAY to HOLIDAY_DAYS.toInt()
        }
    }

    fun formatVietnamClock(nowMillis: Long): String {
        val cal = Calendar.getInstance(vietnamTimeZone).apply {
            timeInMillis = nowMillis
        }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)
        return String.format(
            Locale.ROOT,
            "%02d/%02d/%04d • %02d:%02d:%02d",
            day, month, year, hour, minute, second
        )
    }

    fun calculateRemaining(nowMillis: Long, targetMillis: Long): RemainingParts {
        val diff = (targetMillis - nowMillis).coerceAtLeast(0L)
        val totalSeconds = diff / 1000L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return RemainingParts(days, hours, minutes, seconds)
    }

    data class RemainingParts(
        val days: Long,
        val hours: Long,
        val minutes: Long,
        val seconds: Long
    )
}
