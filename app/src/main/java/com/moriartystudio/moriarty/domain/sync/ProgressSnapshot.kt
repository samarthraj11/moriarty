package com.moriartystudio.moriarty.domain.sync

import java.time.LocalDate

data class PuzzleRecord(val points: Int? = null, val solved: Boolean = false, val skipped: Boolean = false)

data class DayRecord(val points: Int = 0, val played: Int = 0, val dailyDone: Boolean = false)

/** Everything about a player's progress that is backed up. */
data class ProgressSnapshot(
    val puzzles: Map<Int, PuzzleRecord> = emptyMap(),
    val days: Map<LocalDate, DayRecord> = emptyMap(),
    val bestCorrectRun: Int = 0,
    val dailyStart: LocalDate? = null,
    /** How many times progress has been reset for this account, or [NEVER_SYNCED]. */
    val resetEpoch: Int = NEVER_SYNCED,
) {
    companion object {
        /** Data that has never met an account, such as a guest's: no reset can have made it stale. */
        const val NEVER_SYNCED = -1
    }
}

object ProgressMerge {
    /**
     * Folds the cloud's copy into the phone's. Nothing either side has earned is dropped, which keeps a
     * puzzle solved while a sync was in flight. For a puzzle scored on both, the cloud's score stands.
     * A newer reset in the cloud replaces the phone's data altogether.
     */
    fun merge(local: ProgressSnapshot, cloud: ProgressSnapshot): ProgressSnapshot {
        if (replacesPhone(local, cloud)) return cloud
        return ProgressSnapshot(
            puzzles = (local.puzzles.keys + cloud.puzzles.keys).associateWith { level ->
                val mine = local.puzzles[level] ?: PuzzleRecord()
                val theirs = cloud.puzzles[level] ?: PuzzleRecord()
                PuzzleRecord(theirs.points ?: mine.points, mine.solved || theirs.solved, mine.skipped || theirs.skipped)
            },
            days = (local.days.keys + cloud.days.keys).associateWith { day ->
                val mine = local.days[day] ?: DayRecord()
                val theirs = cloud.days[day] ?: DayRecord()
                val fuller = if (mine.played > theirs.played) mine else theirs
                DayRecord(fuller.points, fuller.played, mine.dailyDone || theirs.dailyDone)
            },
            bestCorrectRun = maxOf(local.bestCorrectRun, cloud.bestCorrectRun),
            dailyStart = listOfNotNull(local.dailyStart, cloud.dailyStart).minOrNull(),
            resetEpoch = maxOf(local.resetEpoch, cloud.resetEpoch),
        )
    }

    /** True when progress was reset elsewhere after this phone last synced. */
    fun replacesPhone(local: ProgressSnapshot, cloud: ProgressSnapshot): Boolean =
        local.resetEpoch != ProgressSnapshot.NEVER_SYNCED && cloud.resetEpoch > local.resetEpoch
}
