package com.moriartystudio.moriarty.data.account

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.moriartystudio.moriarty.data.remote.Session
import org.json.JSONObject
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Keeps the Supabase session, encrypted with a key that never leaves this phone's keystore. */
class SessionStore(context: Context) {
    // Its own file, so it can be left out of Android backup (see res/xml).
    private val preferences = context.getSharedPreferences("moriarty_session", Context.MODE_PRIVATE)

    fun current(): Session? = runCatching {
        val (iv, data) = (preferences.getString(SESSION, null) ?: return null).split(':').map(Base64.getDecoder()::decode)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv)) }
        val json = JSONObject(String(cipher.doFinal(data)))
        Session(json.getString("access"), json.getString("refresh"), json.getLong("expiresAt"), json.getString("userId"))
    }.getOrNull()

    fun save(session: Session) {
        val json = JSONObject().put("access", session.accessToken).put("refresh", session.refreshToken)
            .put("expiresAt", session.expiresAt).put("userId", session.userId)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, key()) }
        val encoder = Base64.getEncoder()
        val sealed = "${encoder.encodeToString(cipher.iv)}:${encoder.encodeToString(cipher.doFinal(json.toString().toByteArray()))}"
        preferences.edit().putString(SESSION, sealed).apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val SESSION = "session"
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "moriarty_session_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
