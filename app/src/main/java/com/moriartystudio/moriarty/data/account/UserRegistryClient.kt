package com.moriartystudio.moriarty.data.account

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Registers players in our Supabase `app_users` table by calling the `register_user` database
 * function (see supabase/migrations). It finds the row for a Google ID or creates it, and returns
 * our own user id either way.
 */
class UserRegistryClient(private val projectUrl: String, private val publishableKey: String) {
    val isConfigured: Boolean get() = projectUrl.isNotBlank() && publishableKey.isNotBlank()

    /** Returns our user id for [googleId]. Throws [IOException] on any failure. */
    suspend fun register(googleId: String): String = withContext(Dispatchers.IO) {
        val connection = URL("${projectUrl.trimEnd('/')}/rest/v1/rpc/register_user").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("apikey", publishableKey)
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(JSONObject().put("p_google_id", googleId).toString().toByteArray()) }
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("Registration failed ($code)")
            // The function returns a bare uuid, which arrives as a JSON string.
            connection.inputStream.bufferedReader().use { it.readText() }.trim().trim('"').also {
                if (it.isEmpty()) throw IOException("Registration returned no id")
            }
        } finally {
            connection.disconnect()
        }
    }
}
