package com.moriartystudio.moriarty.data.account

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.moriartystudio.moriarty.domain.account.Account
import java.security.MessageDigest
import java.util.UUID

sealed interface GoogleSignInResult {
    /** [idToken] is Google's signed proof of who this is, issued for [rawNonce]; Supabase checks both. */
    data class Success(val account: Account, val idToken: String, val rawNonce: String) : GoogleSignInResult
    /** The player closed the account chooser. */
    data class Cancelled(val reason: String?) : GoogleSignInResult
    /** No web client ID is configured in local.properties. */
    data object NotConfigured : GoogleSignInResult
    data class Failed(val reason: String?) : GoogleSignInResult
}

/** Google sign-in through Android's Credential Manager (the account chooser sheet). */
class GoogleSignInClient(private val webClientId: String) {
    val isConfigured: Boolean get() = webClientId.isNotBlank()

    /** [activityContext] must be an Activity so the chooser can be shown on top of it. */
    suspend fun signIn(activityContext: Context): GoogleSignInResult {
        if (!isConfigured) return GoogleSignInResult.NotConfigured
        val manager = CredentialManager.create(activityContext)
        // Google embeds the hashed nonce in the token, so a captured token can't be passed off as a new sign-in.
        val rawNonce = UUID.randomUUID().toString()
        val hashedNonce = MessageDigest.getInstance("SHA-256").digest(rawNonce.toByteArray()).joinToString("") { "%02x".format(it) }
        // Listing every Google account on the phone, not only ones that have used this app, shows as a bottom sheet.
        val bottomSheet = GetGoogleIdOption.Builder()
            .setServerClientId(webClientId)
            .setFilterByAuthorizedAccounts(false)
            .setNonce(hashedNonce)
            .build()
        suspend fun fromSheet() = manager.getCredential(activityContext, GetCredentialRequest(listOf(bottomSheet))).credential
        return try {
            val credential = try {
                try {
                    fromSheet()
                } catch (_: NoCredentialException) {
                    // A cold Google service can miss Android's response time limit; it usually answers the second time.
                    fromSheet()
                }
            } catch (_: NoCredentialException) {
                // The sheet has nothing to show with no account on the phone, or after repeated dismissals.
                // Google's dialog still works then, and lets the player add an account.
                val dialog = GetSignInWithGoogleOption.Builder(webClientId).setNonce(hashedNonce).build()
                manager.getCredential(activityContext, GetCredentialRequest(listOf(dialog))).credential
            }
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val google = GoogleIdTokenCredential.createFrom(credential.data)
                GoogleSignInResult.Success(
                    Account(google.displayName ?: google.id.substringBefore('@'), google.id, google.profilePictureUri?.toString()),
                    google.idToken,
                    rawNonce,
                )
            } else {
                GoogleSignInResult.Failed("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled("${e.javaClass.simpleName}: ${e.message}")
        } catch (e: GetCredentialException) {
            GoogleSignInResult.Failed("${e.javaClass.simpleName}: ${e.message}")
        } catch (e: GoogleIdTokenParsingException) {
            // The message could quote the token, so only the kind of error is shown.
            GoogleSignInResult.Failed(e.javaClass.simpleName)
        }
    }

    /** Forgets the Google account so the chooser shows again next time. */
    suspend fun signOut(context: Context) {
        runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
    }
}
