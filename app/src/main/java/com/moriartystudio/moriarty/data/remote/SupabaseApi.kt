package com.moriartystudio.moriarty.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** A signed-in Supabase session. [expiresAt] is in epoch seconds. */
data class Session(val accessToken: String, val refreshToken: String, val expiresAt: Long, val userId: String)

/** A request Supabase answered with an error status. */
class SupabaseException(val status: Int, reason: String? = null) :
    IOException("Supabase request failed ($status)" + reason?.let { ": $it" }.orEmpty())

/** The few Supabase web calls the app makes: Google sign-in through Supabase Auth and our database functions. */
class SupabaseApi(private val projectUrl: String, private val publishableKey: String) {
    val isConfigured: Boolean get() = projectUrl.isNotBlank() && publishableKey.isNotBlank()

    /** Supabase checks Google's signature on [idToken] and that it was issued for [rawNonce]. */
    suspend fun signInWithGoogle(idToken: String, rawNonce: String): Session = session(
        "token?grant_type=id_token",
        JSONObject().put("provider", "google").put("id_token", idToken).put("nonce", rawNonce),
    )

    suspend fun refresh(refreshToken: String): Session =
        session("token?grant_type=refresh_token", JSONObject().put("refresh_token", refreshToken))

    suspend fun signOut(accessToken: String) {
        post("auth/v1/logout?scope=local", JSONObject(), accessToken)
    }

    /** Calls the database function [name] as the signed-in player and returns the raw JSON reply. */
    suspend fun call(name: String, arguments: JSONObject, accessToken: String): String =
        post("rest/v1/rpc/$name", arguments, accessToken)

    private suspend fun session(path: String, body: JSONObject): Session {
        val json = JSONObject(post("auth/v1/$path", body, null))
        return Session(
            accessToken = json.getString("access_token"),
            refreshToken = json.getString("refresh_token"),
            expiresAt = System.currentTimeMillis() / 1000 + json.getLong("expires_in"),
            userId = json.getJSONObject("user").getString("id"),
        )
    }

    /** Supabase's own short explanation of an error, if it sent one. */
    private fun errorReason(connection: HttpURLConnection): String? = runCatching {
        val json = JSONObject(connection.errorStream.bufferedReader().use { it.readText() })
        listOf("msg", "error_description", "message").firstNotNullOfOrNull { json.optString(it).ifBlank { null } }
    }.getOrNull()

    private suspend fun post(path: String, body: JSONObject, accessToken: String?): String = withContext(Dispatchers.IO) {
        val connection = URL("${projectUrl.trimEnd('/')}/$path").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("apikey", publishableKey)
            connection.setRequestProperty("Content-Type", "application/json")
            if (accessToken != null) connection.setRequestProperty("Authorization", "Bearer $accessToken")
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
            val status = connection.responseCode
            if (status !in 200..299) throw SupabaseException(status, errorReason(connection))
            // Sign-out and account deletion answer with no body.
            if (status == 204) "" else connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
