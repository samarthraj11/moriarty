package com.moriartystudio.moriarty.feature.auth

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.moriartystudio.moriarty.app.AppContainer
import com.moriartystudio.moriarty.data.account.GoogleSignInResult
import com.moriartystudio.moriarty.domain.account.Account
import kotlinx.coroutines.launch

/** Drives the Google chooser and reports back; shared by the welcome screen and Profile. */
class GoogleSignInLauncher internal constructor(val busy: Boolean, val start: () -> Unit)

@Composable
fun rememberGoogleSignIn(onSignedIn: (Account) -> Unit): GoogleSignInLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    return GoogleSignInLauncher(busy) {
        if (!busy) {
            busy = true
            scope.launch {
                when (val result = if (AppContainer.userRegistry.isConfigured) AppContainer.googleSignIn.signIn(context) else GoogleSignInResult.NotConfigured) {
                    is GoogleSignInResult.Success -> {
                        // Find or create this Google ID in our users table; the player only counts as signed in once that works.
                        val userId = runCatching { AppContainer.userRegistry.register(result.googleId) }.getOrNull()
                        if (userId == null) {
                            Toast.makeText(context, "Couldn't create your account. Check your connection and try again.", Toast.LENGTH_LONG).show()
                        } else {
                            val account = result.account.copy(userId = userId)
                            AppContainer.accounts.save(account)
                            onSignedIn(account)
                        }
                    }
                    GoogleSignInResult.Cancelled -> Unit
                    GoogleSignInResult.NotConfigured ->
                        Toast.makeText(context, "Sign-in isn't set up yet. Add GOOGLE_WEB_CLIENT_ID, SUPABASE_URL and SUPABASE_ANON_KEY to local.properties.", Toast.LENGTH_LONG).show()
                    is GoogleSignInResult.Failed ->
                        Toast.makeText(context, "Couldn't sign in with Google. Try again.", Toast.LENGTH_SHORT).show()
                }
                busy = false
            }
        }
    }
}
