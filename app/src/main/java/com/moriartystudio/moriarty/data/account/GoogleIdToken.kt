package com.moriartystudio.moriarty.data.account

import org.json.JSONObject
import java.util.Base64

internal object GoogleIdToken {
    /** The stable Google account id (the `sub` claim) from an ID token's payload. Not verified: it only keys our own table. */
    fun subject(idToken: String): String? = runCatching {
        val payload = idToken.split('.')[1]
        JSONObject(String(Base64.getUrlDecoder().decode(payload))).getString("sub").takeIf { it.isNotBlank() }
    }.getOrNull()
}
