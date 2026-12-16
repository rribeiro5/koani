package io.github.rribeiro5.koani.util

import io.github.rribeiro5.koani.error.UnauthorizedException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RequireAuthTest {

    @Test
    fun `requireAuth should throw UnauthorizedException when token is null`() {
        var messageEvaluated = false
        val exception = assertFailsWith<UnauthorizedException> {
            requireAuth(null) {
                messageEvaluated = true
                "User is not authenticated"
            }
        }

        assertTrue(messageEvaluated)
        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
        assertEquals("User is not authenticated", exception.message)
    }

    @Test
    fun `requireAuth should throw UnauthorizedException when token is blank`() {
        var messageEvaluated = false
        val exception = assertFailsWith<UnauthorizedException> {
            requireAuth("   ") {
                messageEvaluated = true
                "User is not authenticated"
            }
        }

        assertTrue(messageEvaluated)
        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
        assertEquals("User is not authenticated", exception.message)
    }

    @Test
    fun `requireAuth should not throw exception or evaluate lazyMessage when token is present`() {
        var messageEvaluated = false

        requireAuth("valid-access-token") {
            messageEvaluated = true
            "User is not authenticated"
        }

        assertFalse(messageEvaluated)
    }
}
