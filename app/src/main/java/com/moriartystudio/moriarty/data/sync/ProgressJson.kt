package com.moriartystudio.moriarty.data.sync

import com.moriartystudio.moriarty.domain.sync.DayRecord
import com.moriartystudio.moriarty.domain.sync.ProgressSnapshot
import com.moriartystudio.moriarty.domain.sync.PuzzleRecord
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** The shape `sync_progress` takes and returns (see supabase/migrations). */
object ProgressJson {
    fun write(snapshot: ProgressSnapshot): JSONObject = JSONObject()
        .put("resetEpoch", snapshot.resetEpoch)
        .put("bestCorrectRun", snapshot.bestCorrectRun)
        .put("dailyStart", snapshot.dailyStart?.toString() ?: JSONObject.NULL)
        .put("puzzles", JSONArray(snapshot.puzzles.map { (level, p) ->
            JSONObject().put("level", level).put("points", p.points ?: JSONObject.NULL).put("solved", p.solved).put("skipped", p.skipped)
        }))
        .put("days", JSONArray(snapshot.days.map { (day, d) ->
            JSONObject().put("day", day.toString()).put("points", d.points).put("played", d.played).put("daily", d.dailyDone)
        }))

    fun read(json: String): ProgressSnapshot {
        val root = JSONObject(json)
        val puzzles = root.getJSONArray("puzzles")
        val days = root.getJSONArray("days")
        return ProgressSnapshot(
            puzzles = (0 until puzzles.length()).map(puzzles::getJSONObject).associate {
                it.getInt("level") to PuzzleRecord(if (it.isNull("points")) null else it.getInt("points"), it.getBoolean("solved"), it.getBoolean("skipped"))
            },
            days = (0 until days.length()).map(days::getJSONObject).associate {
                LocalDate.parse(it.getString("day")) to DayRecord(it.getInt("points"), it.getInt("played"), it.getBoolean("daily"))
            },
            bestCorrectRun = root.getInt("bestCorrectRun"),
            dailyStart = if (root.isNull("dailyStart")) null else LocalDate.parse(root.getString("dailyStart")),
            resetEpoch = root.getInt("resetEpoch"),
        )
    }
}
