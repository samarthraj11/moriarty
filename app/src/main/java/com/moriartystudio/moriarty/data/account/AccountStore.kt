package com.moriartystudio.moriarty.data.account

import android.content.Context
import com.moriartystudio.moriarty.domain.account.Account

/** Remembers who is signed in. Kept apart from game data so Reset progress doesn't sign anyone out. */
class AccountStore(context: Context) {
    private val preferences = context.getSharedPreferences("moriarty_app", Context.MODE_PRIVATE)

    fun current(): Account? {
        val email = preferences.getString(EMAIL, null) ?: return null
        return Account(preferences.getString(NAME, null) ?: email.substringBefore('@'), email, preferences.getString(PHOTO, null), preferences.getString(USER_ID, null))
    }

    fun save(account: Account) {
        preferences.edit().putString(NAME, account.name).putString(EMAIL, account.email).putString(PHOTO, account.photoUrl).putString(USER_ID, account.userId).apply()
    }

    fun clear() {
        preferences.edit().remove(NAME).remove(EMAIL).remove(PHOTO).remove(USER_ID).apply()
    }

    private companion object {
        const val NAME = "account_name"
        const val EMAIL = "account_email"
        const val PHOTO = "account_photo"
        const val USER_ID = "account_user_id"
    }
}
