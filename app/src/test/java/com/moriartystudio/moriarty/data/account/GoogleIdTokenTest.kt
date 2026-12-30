package com.moriartystudio.moriarty.data.account

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Base64

class GoogleIdTokenTest {
    private fun token(payload: String) =
        "header." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.toByteArray()) + ".signature"

    @Test fun `reads the subject claim`() {
        assertEquals("1234567890", GoogleIdToken.subject(token("""{"sub":"1234567890","email":"a@b.c"}""")))
    }

    @Test fun `bad tokens give null`() {
        assertNull(GoogleIdToken.subject("not-a-jwt"))
        assertNull(GoogleIdToken.subject(token("""{"email":"a@b.c"}""")))
        assertNull(GoogleIdToken.subject(token("""{"sub":""}""")))
    }
}
