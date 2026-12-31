package com.moriartystudio.moriarty.data.sync

import android.util.Log
import com.moriartystudio.moriarty.data.account.AccountStore
import com.moriartystudio.moriarty.data.account.SessionStore
import com.moriartystudio.moriarty.data.remote.Session
import com.moriartystudio.moriarty.data.remote.SupabaseApi
import com.moriartystudio.moriarty.data.remote.SupabaseException
import com.moriartystudio.moriarty.data.repository.LocalGameRepository
import com.moriartystudio.moriarty.domain.account.Account
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

enum class BackupStatus {
    /** Nobody is signed in. */
    Guest,
    /** Signed in before cloud save, or the session ran out: progress is not being copied. */
    SignInAgain,
    Syncing,
    BackedUp,
    /** The last attempt failed; the next one catches up. */
    Waiting,
}

/** Signs players in and out of the cloud and keeps their progress there in step with the phone. */
class CloudSave(
    private val api: SupabaseApi,
    private val accounts: AccountStore,
    private val sessions: SessionStore,
    private val repository: LocalGameRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    // One cloud operation at a time, so a sync can't run alongside a reset or a sign-out.
    private val lock = Mutex()

    private val mutableStatus = MutableStateFlow(initialStatus())
    val status: StateFlow<BackupStatus> = mutableStatus.asStateFlow()

    private val mutableRevision = MutableStateFlow(0)
    /** Goes up whenever a sync changes the progress on the phone, so screens can re-read it. */
    val revision: StateFlow<Int> = mutableRevision.asStateFlow()

    val isConfigured: Boolean get() = api.isConfigured

    /** Sends the latest progress in the background. */
    fun requestSync() {
        scope.launch { sync() }
    }

    /** Verifies the Google sign-in with Supabase, then brings the account's progress onto this phone. */
    suspend fun signIn(account: Account, idToken: String, rawNonce: String): Account {
        val saved = lock.withLock {
            val session = api.signInWithGoogle(idToken, rawNonce)
            // A guest's progress joins the account. Another account's progress does not.
            repository.claim(session.userId)
            sessions.save(session)
            account.copy(userId = session.userId).also(accounts::save)
        }
        mutableRevision.update { it + 1 }
        sync()
        return saved
    }

    suspend fun sync() = lock.withLock {
        if (accounts.current() == null) {
            mutableStatus.value = BackupStatus.Guest
            return@withLock
        }
        mutableStatus.value = BackupStatus.Syncing
        mutableStatus.value = try {
            val token = accessToken()
            if (token == null) {
                BackupStatus.SignInAgain
            } else {
                if (repository.resetPending) repository.resetSynced(api.call("reset_progress", JSONObject(), token).trim().toInt())
                val sent = repository.snapshot()
                val reply = api.call("sync_progress", JSONObject().put("p", ProgressJson.write(sent)), token)
                // Reset while the request was in flight: drop the reply, the next sync sorts it out.
                if (repository.resetPending) {
                    BackupStatus.Waiting
                } else {
                    if (repository.merge(ProgressJson.read(reply))) mutableRevision.update { it + 1 }
                    BackupStatus.BackedUp
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Sync failed", e)
            BackupStatus.Waiting
        }
    }

    /** Erases progress on the phone now, and in the cloud as soon as it can be reached. */
    fun reset() {
        // Signed out, only the phone is cleared: the account's backup is left alone.
        if (accounts.current() == null) repository.wipe() else repository.resetProgress()
        mutableRevision.update { it + 1 }
        requestSync()
    }

    /** Signs out, leaving the progress on the phone. */
    suspend fun signOut() {
        sync() // Last chance to upload.
        lock.withLock {
            sessions.current()?.let { runCatching { api.signOut(it.accessToken) } }
            forget()
        }
    }

    /** Deletes the account and its progress, in the cloud and on the phone. Throws if the cloud can't be reached. */
    suspend fun deleteAccount() = lock.withLock {
        val token = checkNotNull(accessToken()) { "Sign in again to delete the account." }
        api.call("delete_account", JSONObject(), token)
        repository.wipe()
        forget()
        mutableRevision.update { it + 1 }
    }

    private fun forget() {
        sessions.clear()
        accounts.clear()
        mutableStatus.value = BackupStatus.Guest
    }

    /** A token that is still good, renewing it if needed. Null means the player has to sign in again. */
    private suspend fun accessToken(): String? {
        val session: Session = sessions.current() ?: return null
        if (session.expiresAt - 60 > System.currentTimeMillis() / 1000) return session.accessToken
        return try {
            api.refresh(session.refreshToken).also(sessions::save).accessToken
        } catch (e: SupabaseException) {
            if (e.status !in 400..403) throw e
            sessions.clear()
            null
        }
    }

    private fun initialStatus() = when {
        accounts.current() == null -> BackupStatus.Guest
        sessions.current() == null -> BackupStatus.SignInAgain
        else -> BackupStatus.Waiting
    }

    private companion object {
        const val TAG = "CloudSave"
    }
}
