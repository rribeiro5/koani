package io.github.rribeiro5.koani.auth.persistence.ksafe

import eu.anifantakis.lib.ksafe.KSafe
import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalKoaniApi::class)
class KSafeTokenManagerTest {

    private fun createSubject(kSafe: KSafe = mockk()) = KSafeTokenManager(kSafe)

    @Test
    fun `accessToken retrieves stored access token from kSafe`() {
        val kSafe = mockk<KSafe>()
        val tokenManager = createSubject(kSafe)
        every { kSafe.getDirect<String?>("access_token", null) } returns "test_access_token"

        assertEquals("test_access_token", tokenManager.accessToken())

        verify { kSafe.getDirect<String?>("access_token", null) }
    }

    @Test
    fun `accessToken returns null when not present in kSafe`() {
        val kSafe = mockk<KSafe>()
        val tokenManager = createSubject(kSafe)
        every { kSafe.getDirect<String?>("access_token", null) } returns null

        assertNull(tokenManager.accessToken())

        verify { kSafe.getDirect<String?>("access_token", null) }
    }

    @Test
    fun `refreshToken retrieves stored refresh token from kSafe`() {
        val kSafe = mockk<KSafe>()
        val tokenManager = createSubject(kSafe)
        every { kSafe.getDirect<String?>("refresh_token", null) } returns "test_refresh_token"

        assertEquals("test_refresh_token", tokenManager.refreshToken())

        verify { kSafe.getDirect<String?>("refresh_token", null) }
    }

    @Test
    fun `refreshToken returns null when not present in kSafe`() {
        val kSafe = mockk<KSafe>()
        val tokenManager = createSubject(kSafe)
        every { kSafe.getDirect<String?>("refresh_token", null) } returns null

        assertNull(tokenManager.refreshToken())

        verify { kSafe.getDirect<String?>("refresh_token", null) }
    }

    @Test
    fun `storeTokens stores both access and refresh tokens when refresh token is provided`() {
        val kSafe = mockk<KSafe>()
        val tokenManager = createSubject(kSafe)
        every { kSafe.putDirect("access_token", "new_access_token") } returns Unit
        every { kSafe.putDirect("refresh_token", "new_refresh_token") } returns Unit

        tokenManager.storeTokens("new_access_token", "new_refresh_token")

        verify { kSafe.putDirect("access_token", "new_access_token") }
        verify { kSafe.putDirect("refresh_token", "new_refresh_token") }
    }

    @Test
    fun `storeTokens stores access token and deletes refresh token when refresh token is null`() {
        val kSafe = mockk<KSafe>()
        val tokenManager = createSubject(kSafe)
        every { kSafe.putDirect("access_token", "new_access_token") } returns Unit
        every { kSafe.deleteDirect("refresh_token") } returns Unit

        tokenManager.storeTokens("new_access_token", null)

        verify { kSafe.putDirect("access_token", "new_access_token") }
        verify { kSafe.deleteDirect("refresh_token") }
    }

    @Test
    fun `clearTokens deletes both access token and refresh token`() {
        val kSafe = mockk<KSafe>()
        val tokenManager = createSubject(kSafe)
        every { kSafe.deleteDirect("access_token") } returns Unit
        every { kSafe.deleteDirect("refresh_token") } returns Unit

        tokenManager.clearTokens()

        verify { kSafe.deleteDirect("access_token") }
        verify { kSafe.deleteDirect("refresh_token") }
    }
}
