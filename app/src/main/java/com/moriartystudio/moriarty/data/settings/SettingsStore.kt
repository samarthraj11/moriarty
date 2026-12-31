package com.moriartystudio.moriarty.data.settings

import android.content.Context

/** The player's choices. Kept apart from game data so Reset progress leaves them alone. */
class SettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences("moriarty_app", Context.MODE_PRIVATE)

    var haptics: Boolean
        get() = preferences.getBoolean("haptics", true)
        set(value) = preferences.edit().putBoolean("haptics", value).apply()

    var showTimer: Boolean
        get() = preferences.getBoolean("show_timer", true)
        set(value) = preferences.edit().putBoolean("show_timer", value).apply()
}
