package com.moriartystudio.moriarty.feature.auth

import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import com.moriartystudio.moriarty.app.AppContainer
import com.moriartystudio.moriarty.core.designsystem.ConfirmSheet
import com.moriartystudio.moriarty.core.designsystem.rememberAppVersion
import com.moriartystudio.moriarty.data.remote.SupabaseException
import com.moriartystudio.moriarty.data.account.GoogleSignInResult
import com.moriartystudio.moriarty.domain.account.Account
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

private const val GIVE_UP_SECONDS = 20

/** Drives the Google chooser and reports back; shared by the welcome screen and Profile. */
class GoogleSignInLauncher internal constructor(val busy: Boolean, val start: () -> Unit)

/** Why a sign-in didn't finish: [message] for the player, [details] for whoever has to fix it. */
private data class SignInFailure(val message: String, val details: String)

@Composable
fun rememberGoogleSignIn(onSignedIn: (Account) -> Unit): GoogleSignInLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val window = LocalWindowInfo.current
    val version = rememberAppVersion()
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<SignInFailure?>(null) }
    val start: () -> Unit = start@{
        if (busy) return@start
        busy = true
        failure = null
        scope.launch {
            val chooser = async { if (AppContainer.cloud.isConfigured) AppContainer.googleSignIn.signIn(context) else GoogleSignInResult.NotConfigured }
            // Google sometimes never answers. Its screens take focus away from ours, so time spent
            // still focused is time with nothing to tap; time spent choosing an account doesn't count.
            val watchdog = launch {
                var waiting = 0
                while (waiting < GIVE_UP_SECONDS) {
                    delay(1_000)
                    waiting = if (window.isWindowFocused) waiting + 1 else 0
                }
                chooser.cancel()
            }
            val answer = try {
                chooser.await()
            } catch (_: CancellationException) {
                ensureActive() // Only the watchdog's cancel is handled here, not leaving the screen.
                null
            }
            watchdog.cancel()
            when (val result = answer) {
                null -> failure = SignInFailure(
                    "Google didn't respond. Check your internet and update Google Play services, then try again.",
                    "No answer in $GIVE_UP_SECONDS seconds",
                )
                is GoogleSignInResult.Success -> {
                    // The player only counts as signed in once Supabase has verified them.
                    runCatching { AppContainer.cloud.signIn(result.account, result.idToken, result.rawNonce) }
                        .onSuccess(onSignedIn)
                        .onFailure {
                            Log.w("SignIn", "Supabase sign-in failed", it)
                            failure = SignInFailure(
                                if (it is SupabaseException) "Our server didn't accept the sign-in."
                                else "Couldn't reach our server. Check your connection and try again.",
                                "${it.javaClass.simpleName}: ${it.message}",
                            )
                        }
                }
                is GoogleSignInResult.Cancelled -> failure = SignInFailure(
                    "Google sign-in was closed before it finished.",
                    result.reason.orEmpty(),
                )
                GoogleSignInResult.NotConfigured -> failure = SignInFailure(
                    "Sign-in isn't set up in this version of the app.",
                    "Missing GOOGLE_WEB_CLIENT_ID, SUPABASE_URL or SUPABASE_ANON_KEY",
                )
                is GoogleSignInResult.Failed -> failure = SignInFailure(
                    "Google couldn't sign you in. Try again.",
                    result.reason.orEmpty(),
                )
            }
            busy = false
        }
    }
    failure?.let {
        ConfirmSheet(
            title = "Couldn't sign in",
            message = "${it.message}\n\nDetails: ${it.details.take(200)}\nApp $version · Android ${Build.VERSION.RELEASE}",
            confirmLabel = "Try again",
            dismissLabel = "Close",
            onConfirm = start,
            onDismiss = { failure = null },
        )
    }
    return GoogleSignInLauncher(busy, start)
}
