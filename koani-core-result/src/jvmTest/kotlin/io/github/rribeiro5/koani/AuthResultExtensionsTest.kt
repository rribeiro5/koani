package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.auth.Session
import io.github.rribeiro5.koani.auth.TokenManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class AuthResultExtensionsTest {

    @Test
    fun `buildAuthorizationUrlWithResult delegates all parameters`() {
        val auth = mockk<KoaniClient.Auth>()
        val expected = "https://example.test/authorize"
        val verifier = "a".repeat(43)
        every {
            auth.buildAuthorizationUrl(
                redirectUri = "https://example.test/callback",
                codeVerifier = verifier,
                state = "state",
            )
        } returns expected

        assertSame(
            expected,
            auth.buildAuthorizationUrlWithResult(
                redirectUri = "https://example.test/callback",
                codeVerifier = verifier,
                state = "state",
            ).getOrThrow(),
        )

        verify(exactly = 1) {
            auth.buildAuthorizationUrl(
                redirectUri = "https://example.test/callback",
                codeVerifier = verifier,
                state = "state",
            )
        }
    }

    @Test
    fun `buildAuthorizationUrlWithResult returns delegate exception as failure`() {
        val auth = mockk<KoaniClient.Auth>()
        val exception = IllegalStateException("Delegate failed")
        every { auth.buildAuthorizationUrl(any(), any(), any()) } throws exception

        val result = auth.buildAuthorizationUrlWithResult(
            redirectUri = "https://example.test/callback",
            codeVerifier = "verifier",
        )

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `buildAuthorizationUrlWithResult propagates cancellation`() {
        val auth = mockk<KoaniClient.Auth>()
        val exception = CancellationException("Cancelled")
        every { auth.buildAuthorizationUrl(any(), any(), any()) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            auth.buildAuthorizationUrlWithResult(
                redirectUri = "https://example.test/callback",
                codeVerifier = "verifier",
            )
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `authenticateWithResult using authorization code delegates arguments`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val expected = Session("access", "refresh", 3600)
        coEvery {
            auth.authenticate(
                authorizationCode = "code",
                codeVerifier = "verifier",
                redirectUri = "https://example.test/callback",
            )
        } returns expected

        assertSame(
            expected,
            auth.authenticateWithResult(
                authorizationCode = "code",
                codeVerifier = "verifier",
                redirectUri = "https://example.test/callback",
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            auth.authenticate(
                authorizationCode = "code",
                codeVerifier = "verifier",
                redirectUri = "https://example.test/callback",
            )
        }
    }

    @Test
    fun `authenticateWithResult using authorization code returns delegate exception as failure`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { auth.authenticate(any<String>(), any(), any()) } throws exception

        val result = auth.authenticateWithResult(
            authorizationCode = "code",
            codeVerifier = "verifier",
        )

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `authenticateWithResult using authorization code propagates cancellation`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val exception = CancellationException("Cancelled")
        coEvery { auth.authenticate(any<String>(), any(), any()) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            auth.authenticateWithResult(
                authorizationCode = "code",
                codeVerifier = "verifier",
            )
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `authenticateWithResult using callback URI delegates arguments`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val expected = Session("access", "refresh", 3600)
        coEvery {
            auth.authenticate(
                callbackUri = "https://example.test/callback?code=code&state=state",
                codeVerifier = "verifier",
                redirectUri = "https://example.test/callback",
                expectedState = "state",
            )
        } returns expected

        assertSame(
            expected,
            auth.authenticateWithResult(
                callbackUri = "https://example.test/callback?code=code&state=state",
                codeVerifier = "verifier",
                redirectUri = "https://example.test/callback",
                expectedState = "state",
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            auth.authenticate(
                callbackUri = "https://example.test/callback?code=code&state=state",
                codeVerifier = "verifier",
                redirectUri = "https://example.test/callback",
                expectedState = "state",
            )
        }
    }

    @Test
    fun `authenticateWithResult using callback URI returns delegate exception as failure`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { auth.authenticate(any<String>(), any(), any(), any()) } throws exception

        val result = auth.authenticateWithResult(
            callbackUri = "https://example.test/callback?code=code",
            codeVerifier = "verifier",
            redirectUri = null,
            expectedState = null,
        )

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `authenticateWithResult using callback URI propagates cancellation`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val exception = CancellationException("Cancelled")
        coEvery { auth.authenticate(any<String>(), any(), any(), any()) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            auth.authenticateWithResult(
                callbackUri = "https://example.test/callback?code=code",
                codeVerifier = "verifier",
                redirectUri = null,
                expectedState = null,
            )
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `refreshTokensWithResult without argument delegates stored token`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val tokenManager = mockk<TokenManager>()
        val expected = Session("access", "refresh", 3600)
        every { auth.tokenManager } returns tokenManager
        every { tokenManager.refreshToken() } returns "stored-refresh"
        coEvery { auth.refreshTokens(refreshToken = "stored-refresh") } returns expected

        assertSame(expected, auth.refreshTokensWithResult().getOrThrow())

        coVerify(exactly = 1) { auth.refreshTokens(refreshToken = "stored-refresh") }
        verify(exactly = 1) { tokenManager.refreshToken() }
    }

    @Test
    fun `refreshTokensWithResult without argument returns delegate exception as failure`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val tokenManager = mockk<TokenManager>()
        val exception = IllegalStateException("Delegate failed")
        every { auth.tokenManager } returns tokenManager
        every { tokenManager.refreshToken() } returns "stored-refresh"
        coEvery { auth.refreshTokens(refreshToken = "stored-refresh") } throws exception

        val result = auth.refreshTokensWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `refreshTokensWithResult without argument propagates cancellation`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val tokenManager = mockk<TokenManager>()
        val exception = CancellationException("Cancelled")
        every { auth.tokenManager } returns tokenManager
        every { tokenManager.refreshToken() } returns "stored-refresh"
        coEvery { auth.refreshTokens(refreshToken = "stored-refresh") } throws exception

        val thrown = assertFailsWith<CancellationException> {
            auth.refreshTokensWithResult()
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `refreshTokensWithResult with argument delegates token`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val expected = Session("access", "refresh", 3600)
        coEvery { auth.refreshTokens(refreshToken = "explicit-refresh") } returns expected

        assertSame(
            expected,
            auth.refreshTokensWithResult(refreshToken = "explicit-refresh").getOrThrow(),
        )

        coVerify(exactly = 1) { auth.refreshTokens(refreshToken = "explicit-refresh") }
    }

    @Test
    fun `refreshTokensWithResult with argument returns delegate exception as failure`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { auth.refreshTokens(any()) } throws exception

        val result = auth.refreshTokensWithResult(refreshToken = "explicit-refresh")

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `refreshTokensWithResult with argument propagates cancellation`() = runTest {
        val auth = mockk<KoaniClient.Auth>()
        val exception = CancellationException("Cancelled")
        coEvery { auth.refreshTokens(any()) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            auth.refreshTokensWithResult(refreshToken = "explicit-refresh")
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `logoutWithResult returns success`() {
        val auth = mockk<KoaniClient.Auth>()
        every { auth.logout() } returns Unit

        assertSame(Unit, auth.logoutWithResult().getOrThrow())

        verify(exactly = 1) { auth.logout() }
    }

    @Test
    fun `logoutWithResult returns delegate exception as failure`() {
        val auth = mockk<KoaniClient.Auth>()
        val exception = IllegalStateException("Delegate failed")
        every { auth.logout() } throws exception

        val result = auth.logoutWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `logoutWithResult propagates cancellation`() {
        val auth = mockk<KoaniClient.Auth>()
        val exception = CancellationException("Cancelled")
        every { auth.logout() } throws exception

        val thrown = assertFailsWith<CancellationException> { auth.logoutWithResult() }

        assertSame(exception, thrown)
    }
}
