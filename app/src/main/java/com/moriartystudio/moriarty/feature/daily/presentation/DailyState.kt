package com.moriartystudio.moriarty.feature.daily.presentation

import com.moriartystudio.moriarty.domain.daily.DailyStreak
import com.moriartystudio.moriarty.core.model.PuzzleCategory
import java.time.LocalDate
import java.time.YearMonth

data class DailyState(
    val today: LocalDate = LocalDate.now(),
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val playedDays: Set<LocalDate> = emptySet(),
    /** The first day the daily screen was opened; no day before the player started counts as missed. */
    val startDate: LocalDate = LocalDate.now(),
    val puzzleLevel: Int = 1,
    val category: PuzzleCategory = PuzzleCategory.Pattern,
) {
    val month: YearMonth get() = YearMonth.from(today)
    val playedToday: Boolean get() = today in playedDays

    val playedThisMonth: Int get() = playedDays.count { YearMonth.from(it) == month }

    /** A play older than [startDate] (restored from a backup) moves the start back to it. */
    private val firstDay: LocalDate get() = minOf(startDate, playedDays.minOrNull() ?: startDate)

    fun isMissed(date: LocalDate): Boolean = date >= firstDay && date < today && date !in playedDays

    /** Days of this month, since starting, without a daily played. */
    val lapsedThisMonth: Int get() = (1..month.lengthOfMonth()).count { isMissed(month.atDay(it)) }

    /** Yesterday was missed and today isn't played yet, so the streak has just lapsed. */
    val lapsedYesterday: Boolean get() {
        val yesterday = today.minusDays(1)
        return !playedToday && yesterday >= startDate && yesterday !in playedDays
    }

    /** Length of the streak that ended with that miss (0 if there wasn't one). */
    val endedStreak: Int get() = DailyStreak.current(playedDays, today.minusDays(1))
}
