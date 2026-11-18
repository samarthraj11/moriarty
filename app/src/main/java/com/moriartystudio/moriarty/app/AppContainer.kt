package com.moriartystudio.moriarty.app

import android.content.Context
import android.content.SharedPreferences
import com.moriartystudio.moriarty.BuildConfig
import com.moriartystudio.moriarty.data.account.AccountStore
import com.moriartystudio.moriarty.data.account.GoogleSignInClient
import com.moriartystudio.moriarty.data.account.UserRegistryClient
import com.moriartystudio.moriarty.data.repository.LocalGameRepository
import com.moriartystudio.moriarty.domain.repository.GameRepository

object AppContainer {
    private var appPreferences: SharedPreferences? = null
    private var accountStore: AccountStore? = null

    val accounts: AccountStore
        get() = checkNotNull(accountStore) { "AppContainer must be initialized before use." }

    val googleSignIn: GoogleSignInClient by lazy { GoogleSignInClient(BuildConfig.GOOGLE_WEB_CLIENT_ID) }
    val userRegistry: UserRegistryClient by lazy { UserRegistryClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) }
    private var repository: GameRepository? = null

    val gameRepository: GameRepository
        get() = checkNotNull(repository) { "AppContainer must be initialized before use." }

    fun initialize(context: Context) {
        // Kept apart from the game data so resetting progress doesn't replay the welcome screen.
        if (appPreferences == null) appPreferences = context.applicationContext.getSharedPreferences("moriarty_app", Context.MODE_PRIVATE)
        if (accountStore == null) accountStore = AccountStore(context.applicationContext)
        if (repository == null) repository = LocalGameRepository(context.applicationContext)
    }

    /** True when a Google account is remembered on this phone, or the player chose to continue as a guest. */
    fun hasSession(): Boolean = accountStore?.current() != null || (appPreferences?.getBoolean(ONBOARDED, false) ?: true)

    /** Marks the welcome screen as done (signed in, or continuing as a guest) so the next launch opens Home. */
    fun startSession() {
        appPreferences?.edit()?.putBoolean(ONBOARDED, true)?.apply()
    }

    /** Forgets the guest choice too, so the next launch shows the welcome screen again. */
    fun endSession() {
        accountStore?.clear()
        appPreferences?.edit()?.putBoolean(ONBOARDED, false)?.apply()
    }

    private const val ONBOARDED = "onboarded"
}
