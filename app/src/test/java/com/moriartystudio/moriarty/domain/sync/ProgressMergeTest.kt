package com.moriartystudio.moriarty.domain.sync

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ProgressMergeTest {
    private val monday = LocalDate.of(2026, 12, 28)

    @Test
    fun keepsWhatEitherSideEarned() {
        val phone = ProgressSnapshot(puzzles = mapOf(1 to PuzzleRecord(10, solved = true)), bestCorrectRun = 4, dailyStart = monday)
        val cloud = ProgressSnapshot(puzzles = mapOf(2 to PuzzleRecord(skipped = true)), bestCorrectRun = 2, dailyStart = monday.minusDays(3))

        val merged = ProgressMerge.merge(phone, cloud)

        assertEquals(setOf(1, 2), merged.puzzles.keys)
        assertEquals(4, merged.bestCorrectRun)
        assertEquals(monday.minusDays(3), merged.dailyStart)
    }

    @Test
    fun cloudScoreStandsWhenBothScoredAPuzzle() {
        val phone = ProgressSnapshot(puzzles = mapOf(1 to PuzzleRecord(10, solved = true)))
        val cloud = ProgressSnapshot(puzzles = mapOf(1 to PuzzleRecord(-5)))

        assertEquals(PuzzleRecord(-5, solved = true), ProgressMerge.merge(phone, cloud).puzzles[1])
    }

    @Test
    fun theFullerDayCarriesThePoints() {
        val phone = ProgressSnapshot(days = mapOf(monday to DayRecord(points = -5, played = 2)))
        val cloud = ProgressSnapshot(days = mapOf(monday to DayRecord(points = 10, played = 1, dailyDone = true)))

        assertEquals(DayRecord(-5, 2, dailyDone = true), ProgressMerge.merge(phone, cloud).days[monday])
    }

    @Test
    fun aNewerResetReplacesThePhone() {
        val phone = ProgressSnapshot(puzzles = mapOf(1 to PuzzleRecord(10, solved = true)), resetEpoch = 0)
        val cloud = ProgressSnapshot(resetEpoch = 1)

        assertEquals(cloud, ProgressMerge.merge(phone, cloud))
    }

    @Test
    fun aGuestJoiningAResetAccountKeepsTheirProgress() {
        val guest = ProgressSnapshot(puzzles = mapOf(1 to PuzzleRecord(10, solved = true)))
        val cloud = ProgressSnapshot(resetEpoch = 2)

        val merged = ProgressMerge.merge(guest, cloud)

        assertEquals(setOf(1), merged.puzzles.keys)
        assertEquals(2, merged.resetEpoch)
    }
}
