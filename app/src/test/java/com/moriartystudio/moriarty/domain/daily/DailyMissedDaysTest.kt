package com.moriartystudio.moriarty.domain.daily

import com.moriartystudio.moriarty.feature.daily.presentation.DailyState
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyMissedDaysTest {
    private fun day(n: Int) = LocalDate.of(2026, 3, n)

    @Test
    fun `days before starting are not missed`() {
        val state = DailyState(today = day(20), startDate = day(18))
        assertFalse(state.isMissed(day(17)))
        assertTrue(state.isMissed(day(18)))
        assertFalse(state.isMissed(day(20)))
        assertEquals(2, state.lapsedThisMonth)
    }

    @Test
    fun `an earlier play counts as the start`() {
        val state = DailyState(today = day(20), startDate = day(20), playedDays = setOf(day(16)))
        assertFalse(state.isMissed(day(15)))
        assertEquals(3, state.lapsedThisMonth)
    }
}
