package io.github.rribeiro5.koani

import co.touchlab.kermit.ExperimentalKermitApi
import co.touchlab.kermit.Severity
import io.github.rribeiro5.koani.anime.AnimeField
import io.github.rribeiro5.koani.anime.AnimeRankingType
import io.github.rribeiro5.koani.anime.Season
import io.github.rribeiro5.koani.anime.UserAnimeListStatusType
import io.github.rribeiro5.koani.anime.dto.AnimeResponses
import io.github.rribeiro5.koani.auth.MemoryTokenManager
import io.github.rribeiro5.koani.auth.TokenManager
import io.github.rribeiro5.koani.auth.dto.TokenResponses
import io.github.rribeiro5.koani.character.dto.CharacterResponses
import io.github.rribeiro5.koani.di.KoaniContainer
import io.github.rribeiro5.koani.di.assertContains
import io.github.rribeiro5.koani.di.fakeContainer
import io.github.rribeiro5.koani.di.fakeLogWriter
import io.github.rribeiro5.koani.error.BadRequestException
import io.github.rribeiro5.koani.error.NotFoundException
import io.github.rribeiro5.koani.error.OAuthAuthorizationException
import io.github.rribeiro5.koani.error.UnauthorizedException
import io.github.rribeiro5.koani.error.dto.ErrorResponses
import io.github.rribeiro5.koani.forum.dto.ForumResponses
import io.github.rribeiro5.koani.industry.dto.PersonResponses
import io.github.rribeiro5.koani.manga.MangaField
import io.github.rribeiro5.koani.manga.MangaRankingType
import io.github.rribeiro5.koani.manga.UserMangaListSortOption
import io.github.rribeiro5.koani.manga.UserMangaListStatusType
import io.github.rribeiro5.koani.manga.dto.MangaResponses
import io.github.rribeiro5.koani.user.UserField
import io.github.rribeiro5.koani.user.dto.UserResponses
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalKermitApi::class)
class KoaniClientTest {

    private fun createSubject(container: KoaniContainer): KoaniClient {
        return KoaniClient(container)
    }

    private fun authenticatedTokenManager(): TokenManager = MemoryTokenManager().apply {
        storeTokens("access-token-123", "refresh-token-456")
    }

    @Test
    fun `init should log successfully initialized`() {
        val logWriter = fakeLogWriter()
        val container = fakeContainer(
            logLevel = LogLevel.DEBUG,
            logWriter = logWriter,
        )

        createSubject(container)

        logWriter.assertContains {
            message == "KoaniClient successfully initialized"
        }
    }

    @Test
    fun `init should throw exception and log when clientId is blank`() {
        val logWriter = fakeLogWriter()
        val container = fakeContainer(
            clientId = " ",
            logWriter = logWriter,
            logLevel = LogLevel.ERROR
        )

        val exception = assertFailsWith<IllegalArgumentException> {
            createSubject(container)
        }

        assertEquals("Client ID cannot be empty", exception.message)
        logWriter.assertContains {
            message == "Client ID cannot be empty" && severity == Severity.Error
        }
    }

    @Test
    fun `nsfwEnabled should be configurable`() {
        val subject = createSubject(fakeContainer(initialNsfwEnabled = null))

        assertEquals(null, subject.nsfwEnabled)
        subject.nsfwEnabled = true
        assertEquals(true, subject.nsfwEnabled)
        subject.nsfwEnabled = false
        assertEquals(false, subject.nsfwEnabled)
    }

    // region Auth tests
    @Test
    fun `buildAuthorizationUrl should include encoded OAuth and PKCE parameters`() {
        val subject = createSubject(fakeContainer(clientId = "client id"))
        val redirectUri = "myapp://oauth/callback"
        val codeVerifier = "a".repeat(43)

        val url = subject.auth.buildAuthorizationUrl(
            redirectUri = redirectUri,
            codeVerifier = codeVerifier,
            state = "state value",
        )
        val parameters = URLBuilder(url).parameters

        assertTrue(url.startsWith("https://myanimelist.net/v1/oauth2/authorize"))
        assertEquals("code", parameters["response_type"])
        assertEquals("client id", parameters["client_id"])
        assertEquals(codeVerifier, parameters["code_challenge"])
        assertEquals("plain", parameters["code_challenge_method"])
        assertEquals(redirectUri, parameters["redirect_uri"])
        assertEquals("state value", parameters["state"])
    }

    @Test
    fun `buildAuthorizationUrl should omit redirect URI when null`() {
        val subject = createSubject(fakeContainer())

        val url = subject.auth.buildAuthorizationUrl(
            redirectUri = null,
            codeVerifier = "v".repeat(128),
        )
        val parameters = URLBuilder(url).parameters

        assertEquals(null, parameters["redirect_uri"])
    }

    @Test
    fun `buildAuthorizationUrl should omit state URI when null`() {
        val subject = createSubject(fakeContainer())

        val url = subject.auth.buildAuthorizationUrl(
            redirectUri = "myapp://oauth/callback",
            codeVerifier = "v".repeat(128),
            state = null,
        )
        val parameters = URLBuilder(url).parameters

        assertEquals(null, parameters["state"])
    }

    @Test
    fun `buildAuthorizationUrl should reject blank redirect URI`() {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.buildAuthorizationUrl(redirectUri = "", codeVerifier = "v".repeat(50))
        }
    }

    @Test
    fun `buildAuthorizationUrl should reject short code verifier`() {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.buildAuthorizationUrl(redirectUri = null, codeVerifier = "too-short")
        }
    }

    @Test
    fun `buildAuthorizationUrl should reject long code verifier`() {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.buildAuthorizationUrl(redirectUri = null, codeVerifier = "a".repeat(129))
        }
    }

    @Test
    fun `buildAuthorizationUrl should reject code verifier with reserved characters`() {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.buildAuthorizationUrl(redirectUri = null, codeVerifier = "a".repeat(42) + "*")
        }
    }

    @Test
    fun `authenticate should store tokens and return session on success`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = TokenResponses.SUCCESS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val session = subject.auth.authenticate("code", "verifier")

        assertEquals("access-token-123", session.accessToken)
        assertEquals("refresh-token-456", session.refreshToken)
        assertEquals("access-token-123", subject.auth.tokenManager.accessToken())
        assertEquals("refresh-token-456", subject.auth.tokenManager.refreshToken())
    }

    @Test
    fun `authenticate should throw BadRequestException on 400 error`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = ErrorResponses.INVALID_GRANT,
                    status = HttpStatusCode.BadRequest,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val exception = assertFailsWith<BadRequestException> {
            subject.auth.authenticate("invalid-code", "verifier")
        }

        assertEquals("invalid_grant", exception.error)
        assertEquals(
            "The provided authorization grant is invalid.",
            exception.apiMessage
        )
    }

    @Test
    fun `authenticate callback should validate state and exchange code`() = runTest {
        var tokenRequestParameters: io.ktor.http.Parameters? = null
        val container = fakeContainer(
            requestHandler = { request ->
                val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
                tokenRequestParameters = URLBuilder("http://localhost/?$body").parameters.build()
                respond(
                    content = TokenResponses.SUCCESS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val session = subject.auth.authenticate(
            callbackUri = "myapp://oauth/callback?code=authorization%20code&state=state-123",
            codeVerifier = "verifier",
            redirectUri = "myapp://oauth/callback",
            expectedState = "state-123",
        )

        assertEquals("access-token-123", session.accessToken)
        assertEquals("authorization code", tokenRequestParameters?.get("code"))
        assertEquals("verifier", tokenRequestParameters?.get("code_verifier"))
        assertEquals("myapp://oauth/callback", tokenRequestParameters?.get("redirect_uri"))
        assertEquals("authorization_code", tokenRequestParameters?.get("grant_type"))
    }

    @Test
    fun `authenticate callback should reject blank callback URI`() = runTest {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.authenticate(
                callbackUri = "",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = null,
            )
        }
    }

    @Test
    fun `authenticate callback should reject blank expected state when not omitted`() = runTest {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.authenticate(
                callbackUri = "myapp://oauth/callback?code=authorization%20code",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = "",
            )
        }
    }

    @Test
    fun `authenticate callback should accept omitted state when none was expected`() = runTest {
        val subject = createSubject(
            fakeContainer(requestHandler = {
                respond(
                    content = TokenResponses.SUCCESS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            })
        )

        val session = subject.auth.authenticate(
            callbackUri = "myapp://oauth/callback?code=authorization-code",
            codeVerifier = "verifier",
            redirectUri = "myapp://oauth/callback",
            expectedState = null,
        )

        assertEquals("access-token-123", session.accessToken)
    }

    @Test
    fun `authenticate callback should reject state mismatch before token exchange`() = runTest {
        var requestCount = 0
        val subject = createSubject(
            fakeContainer(requestHandler = {
                requestCount++
                respond(
                    content = TokenResponses.SUCCESS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            })
        )

        assertFailsWith<IllegalArgumentException> {
            subject.auth.authenticate(
                callbackUri = "myapp://oauth/callback?code=authorization-code&state=returned",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = "expected",
            )
        }

        assertEquals(0, requestCount)
    }

    @Test
    fun `authenticate callback should reject callback with both error and authorization code`() = runTest {
        var requestCount = 0
        val subject = createSubject(
            fakeContainer(requestHandler = {
                requestCount++
                respond(
                    content = TokenResponses.SUCCESS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            })
        )

        assertFailsWith<IllegalArgumentException> {
            subject.auth.authenticate(
                callbackUri = "myapp://oauth/callback?code=authorization-code&error=access_denied",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = null,
            )
        }

        assertEquals(0, requestCount)
    }

    @Test
    fun `authenticate callback should surface OAuth provider error`() = runTest {
        var requestCount = 0
        val subject = createSubject(
            fakeContainer(requestHandler = {
                requestCount++
                respond(
                    content = TokenResponses.SUCCESS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            })
        )

        val exception = assertFailsWith<OAuthAuthorizationException> {
            subject.auth.authenticate(
                callbackUri = "myapp://oauth/callback?error=access_denied&error_description=User%20cancelled&state=state-123",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = "state-123",
            )
        }

        assertEquals("access_denied", exception.error)
        assertEquals("User cancelled", exception.errorDescription)
        assertEquals(0, requestCount)
    }

    @Test
    fun `authenticate callback should reject missing authorization code`() = runTest {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.authenticate(
                callbackUri = "myapp://oauth/callback?state=state-123",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = "state-123",
            )
        }
    }

    @Test
    fun `authenticate callback should reject multiple authorization codes`() = runTest {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.authenticate(
                callbackUri = "myapp://oauth/callback?code=authorization-code-1&code=authorization-code-2",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = null,
            )
        }
    }

    @Test
    fun `authenticate callback should reject blank authorization codes`() = runTest {
        val subject = createSubject(fakeContainer())

        assertFailsWith<IllegalArgumentException> {
            subject.auth.authenticate(
                callbackUri = "myapp://oauth/callback?code=",
                codeVerifier = "verifier",
                redirectUri = "myapp://oauth/callback",
                expectedState = null,
            )
        }
    }

    @Test
    fun `refreshTokens should store tokens and return session on success`() = runTest {
        val tokenManager = MemoryTokenManager().apply {
            storeTokens("old-access", "old-refresh")
        }
        val container = fakeContainer(
            tokenManager = tokenManager,
            requestHandler = {
                respond(
                    content = TokenResponses.SUCCESS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val session = subject.auth.refreshTokens()

        assertEquals("access-token-123", session.accessToken)
        assertEquals("refresh-token-456", session.refreshToken)
        assertEquals("access-token-123", subject.auth.tokenManager.accessToken())
        assertEquals("refresh-token-456", subject.auth.tokenManager.refreshToken())
    }

    @Test
    fun `refreshTokens should throw UnauthorizedException on 401 error`() = runTest {
        val tokenManager = MemoryTokenManager().apply {
            storeTokens("old-access", "old-refresh")
        }
        val container = fakeContainer(
            tokenManager = tokenManager,
            requestHandler = {
                respond(
                    content = ErrorResponses.INVALID_GRANT,
                    status = HttpStatusCode.Unauthorized,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val exception = assertFailsWith<UnauthorizedException> {
            subject.auth.refreshTokens()
        }

        assertEquals("invalid_grant", exception.error)
    }

    @Test
    fun `refreshTokens should throw IllegalStateException when no token available`() = runTest {
        val container = fakeContainer()
        val subject = createSubject(container)

        val exception = assertFailsWith<IllegalStateException> {
            subject.auth.refreshTokens(refreshToken = null)
        }

        assertEquals("No refresh token available", exception.message)
    }

    @Test
    fun `logout should clear tokens`() {
        val tokenManager = MemoryTokenManager().apply {
            storeTokens("access", "refresh")
        }
        val container = fakeContainer(tokenManager = tokenManager)
        val subject = createSubject(container)

        subject.auth.logout()

        assertEquals(null, subject.auth.tokenManager.accessToken())
        assertEquals(null, subject.auth.tokenManager.refreshToken())
    }
    // endregion

    // region Anime tests
    @Test
    fun `getAnimeList should return mapped anime list`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = AnimeResponses.ANIME_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getAnimeList("cowboy")

        assertEquals(1, result.data.size)
        assertEquals("Cowboy Bebop", result.data[0].title)
    }

    @Test
    fun `getAnimeList should pass fields to service`() = runTest {
        var capturedFields: String? = null
        val container = fakeContainer(
            requestHandler = {
                capturedFields = it.url.parameters["fields"]
                respond(
                    content = AnimeResponses.ANIME_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        subject.anime.getAnimeList(
            query = "cowboy",
            fields = listOf(AnimeField.ID, AnimeField.TITLE, AnimeField.SYNOPSIS)
        )

        assertEquals("id,title,synopsis", capturedFields)
    }

    @Test
    fun `getAnimeDetails should return mapped anime details`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = AnimeResponses.ANIME_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getAnimeDetails(1)

        assertEquals(1, result.id)
        assertEquals("Cowboy Bebop", result.title)
    }

    @Test
    fun `getAnimeDetails should pass fields to service`() = runTest {
        var capturedFields: String? = null
        val container = fakeContainer(
            requestHandler = {
                capturedFields = it.url.parameters["fields"]
                respond(
                    content = AnimeResponses.ANIME_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        subject.anime.getAnimeDetails(
            animeId = 1,
            fields = listOf(AnimeField.ID, AnimeField.MEAN, AnimeField.RANK)
        )

        assertEquals("id,mean,rank", capturedFields)
    }

    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `getAnimeCharacters should return mapped anime characters`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = AnimeResponses.ANIME_CHARACTERS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getAnimeCharacters(42897)

        assertEquals(1, result.data.size)
        assertEquals(66171, result.data[0].character.id)
        assertEquals("Main", result.data[0].role)
    }

    @Test
    fun `getAnimeRanking should return ranked anime list`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = AnimeResponses.ANIME_RANKING,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getAnimeRanking(AnimeRankingType.All)

        assertEquals(1, result.data.size)
        assertEquals("Cowboy Bebop", result.data[0].anime.title)
        assertEquals(1, result.data[0].rank)
    }

    @Test
    fun `getSeasonalAnime should return seasonal anime list`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = AnimeResponses.SEASONAL_ANIME,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getSeasonalAnime(2024, Season.Spring)

        assertEquals(1, result.data.size)
        assertEquals("Cowboy Bebop", result.data[0].title)
    }

    @Test
    fun `getSuggestedAnime should return suggested anime list`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = AnimeResponses.SUGGESTED_ANIME,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getSuggestedAnime()

        assertEquals(1, result.data.size)
        assertEquals("Cowboy Bebop", result.data[0].title)
    }

    @Test
    fun `getSuggestedAnime should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.anime.getSuggestedAnime()
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `getUserAnimeList should return mapped user anime list`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = AnimeResponses.USER_ANIME_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getUserAnimeList()

        assertEquals(1, result.data.size)
        assertEquals("Cowboy Bebop", result.data[0].anime.title)
        assertEquals(UserAnimeListStatusType.Watching, result.data[0].listStatus!!.status)
    }

    @Test
    fun `getUserAnimeList with default user should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.anime.getUserAnimeList(userName = "@me")
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `getUserAnimeList with custom username should not throw early UnauthorizedException when not authenticated`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = AnimeResponses.USER_ANIME_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.getUserAnimeList(userName = "someuser")

        assertEquals(1, result.data.size)
    }

    @Test
    fun `updateUserAnimeListStatus should return mapped updated status`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = AnimeResponses.UPDATE_USER_ANIME_LIST_STATUS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.anime.updateUserAnimeListStatus(
            animeId = 1,
            status = UserAnimeListStatusType.Watching,
            score = 10
        )

        assertEquals(UserAnimeListStatusType.Watching, result.status)
        assertEquals(10, result.score)
    }

    @Test
    fun `updateUserAnimeListStatus should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.anime.updateUserAnimeListStatus(animeId = 1)
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `deleteUserAnimeListItem should complete successfully`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = "",
                    status = HttpStatusCode.OK
                )
            }
        )
        val subject = createSubject(container)

        subject.anime.deleteUserAnimeListItem(animeId = 1)
    }

    @Test
    fun `deleteUserAnimeListItem should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.anime.deleteUserAnimeListItem(animeId = 1)
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `deleteUserAnimeListItem should throw NotFoundException on 404 error`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = ErrorResponses.NOT_FOUND,
                    status = HttpStatusCode.NotFound,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val exception = assertFailsWith<NotFoundException> {
            subject.anime.deleteUserAnimeListItem(animeId = 1)
        }

        assertEquals("not_found", exception.error)
    }
    // endregion

    // region Manga tests
    @Test
    fun `getMangaList should return mapped manga list`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = MangaResponses.MANGA_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.manga.getMangaList("one piece")

        assertEquals(1, result.data.size)
        assertEquals("One Piece", result.data[0].title)
    }

    @Test
    fun `getMangaList should pass fields to service`() = runTest {
        var capturedFields: String? = null
        val container = fakeContainer(
            requestHandler = {
                capturedFields = it.url.parameters["fields"]
                respond(
                    content = MangaResponses.MANGA_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        subject.manga.getMangaList(
            query = "one piece",
            fields = listOf(MangaField.ID, MangaField.TITLE, MangaField.SYNOPSIS)
        )

        assertEquals("id,title,synopsis", capturedFields)
    }

    @Test
    fun `getMangaDetails should return mapped manga details`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = MangaResponses.MANGA_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.manga.getMangaDetails(1)

        assertEquals(1, result.id)
        assertEquals("One Piece", result.title)
    }

    @Test
    fun `getMangaDetails should pass fields to service`() = runTest {
        var capturedFields: String? = null
        val container = fakeContainer(
            requestHandler = {
                capturedFields = it.url.parameters["fields"]
                respond(
                    content = MangaResponses.MANGA_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        subject.manga.getMangaDetails(
            mangaId = 1,
            fields = listOf(MangaField.ID, MangaField.MEAN, MangaField.RANK)
        )

        assertEquals("id,mean,rank", capturedFields)
    }

    @Test
    fun `getMangaRanking should return ranked manga list`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = MangaResponses.MANGA_RANKING,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.manga.getMangaRanking(MangaRankingType.All)

        assertEquals(1, result.data.size)
        assertEquals("One Piece", result.data[0].manga.title)
        assertEquals(1, result.data[0].rank)
    }

    @Test
    fun `getUserMangaList should return mapped user manga list`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = MangaResponses.USER_MANGA_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.manga.getUserMangaList()

        assertEquals(1, result.data.size)
        assertEquals("One Piece", result.data[0].manga.title)
        assertEquals(UserMangaListStatusType.Reading, result.data[0].listStatus!!.status)
    }

    @Test
    fun `getUserMangaList with default user should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.manga.getUserMangaList(userName = "@me")
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `getUserMangaList with custom username should not throw early UnauthorizedException when not authenticated`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = MangaResponses.USER_MANGA_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.manga.getUserMangaList(userName = "someuser")

        assertEquals(1, result.data.size)
    }

    @Test
    fun `getUserMangaList should pass parameters to service`() = runTest {
        var capturedStatus: String? = null
        var capturedSort: String? = null
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                capturedStatus = it.url.parameters["status"]
                capturedSort = it.url.parameters["sort"]
                respond(
                    content = MangaResponses.USER_MANGA_LIST,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        subject.manga.getUserMangaList(
            status = UserMangaListStatusType.Reading,
            sortOption = UserMangaListSortOption.Score
        )

        assertEquals("reading", capturedStatus)
        assertEquals("list_score", capturedSort)
    }

    @Test
    fun `updateUserMangaListStatus should return mapped updated status`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = MangaResponses.UPDATE_USER_MANGA_LIST_STATUS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.manga.updateUserMangaListStatus(
            mangaId = 1,
            status = UserMangaListStatusType.Reading,
            score = 10
        )

        assertEquals(UserMangaListStatusType.Reading, result.status)
        assertEquals(10, result.score)
    }

    @Test
    fun `updateUserMangaListStatus should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.manga.updateUserMangaListStatus(mangaId = 1)
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `deleteUserMangaListItem should complete successfully`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = "",
                    status = HttpStatusCode.OK
                )
            }
        )
        val subject = createSubject(container)

        subject.manga.deleteUserMangaListItem(mangaId = 1)
    }

    @Test
    fun `deleteUserMangaListItem should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.manga.deleteUserMangaListItem(mangaId = 1)
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `deleteUserMangaListItem should throw NotFoundException on 404 error`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = ErrorResponses.NOT_FOUND,
                    status = HttpStatusCode.NotFound,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val exception = assertFailsWith<NotFoundException> {
            subject.manga.deleteUserMangaListItem(mangaId = 1)
        }

        assertEquals("not_found", exception.error)
    }
    // endregion

    // region User tests
    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `getFriends should return mapped friends`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = UserResponses.USER_FRIENDS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.user.getFriends()

        assertEquals(1, result.data.size)
        assertEquals(13271024, result.data[0].id)
        assertEquals("rafa_ribeiro1", result.data[0].name)
        assertEquals("", result.data[0].location)
        assertNotNull(result.data[0].joinedAt)
    }

    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `getFriends should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.user.getFriends()
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `getUserDetails should return mapped user details`() = runTest {
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                respond(
                    content = UserResponses.USER_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.user.getUserDetails()

        assertEquals(1, result.id)
        assertEquals("testuser", result.name)
        assertEquals("male", result.gender)
    }

    @Test
    fun `getUserDetails with default user should throw early UnauthorizedException when not authenticated`() = runTest {
        val subject = createSubject(fakeContainer())

        val exception = assertFailsWith<UnauthorizedException> {
            subject.user.getUserDetails(userName = "@me")
        }

        assertEquals(null, exception.error)
        assertEquals("User is not authenticated", exception.apiMessage)
    }

    @Test
    fun `getUserDetails with custom username should not throw early UnauthorizedException when not authenticated`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = UserResponses.USER_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.user.getUserDetails(userName = "someuser")

        assertEquals(1, result.id)
    }

    @Test
    fun `getUserDetails should pass fields and userName to service`() = runTest {
        var capturedFields: String? = null
        var capturedUserName: String? = null
        val container = fakeContainer(
            tokenManager = authenticatedTokenManager(),
            requestHandler = {
                capturedFields = it.url.parameters["fields"]
                capturedUserName = it.url.encodedPath.split("/").last()
                respond(
                    content = UserResponses.USER_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        subject.user.getUserDetails(
            userName = "rribeiro",
            fields = listOf(UserField.ID, UserField.NAME, UserField.ANIME_STATISTICS)
        )

        assertEquals("id,name,anime_statistics", capturedFields)
        assertEquals("rribeiro", capturedUserName)
    }
    // endregion

    // region Forum tests
    @Test
    fun `getForumBoards should return mapped forum boards`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = ForumResponses.FORUM_BOARDS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.forum.getForumBoards()

        assertEquals(1, result.size)
        assertEquals("MyAnimeList", result[0].title)
    }

    @Test
    fun `getForumTopics should return mapped forum topics`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = ForumResponses.FORUM_TOPICS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.forum.getForumTopics(query = "MAL")

        assertEquals(1, result.data.size)
        assertEquals("Welcome to MAL", result.data[0].title)
        assertEquals(1, result.data[0].createdBy.id)
    }

    @Test
    fun `getForumTopicDetail should return mapped forum topic detail`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = ForumResponses.FORUM_TOPIC_DETAIL,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.forum.getForumTopicDetail(1)

        assertEquals("Welcome to MAL", result.title)
        assertEquals(1, result.posts.data.size)
        assertEquals("Welcome to our community!", result.posts.data[0].body)
        assertEquals("Do you like MAL?", result.poll?.question)
    }
    // endregion

    // region Character tests
    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `getCharacterDetails should return mapped character details`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = CharacterResponses.CHARACTER_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.character.getCharacterDetails(66171)

        assertEquals(66171, result.id)
        assertEquals("Kyouko", result.firstName)
        assertEquals("Hori", result.lastName)
        assertEquals(13026, result.numFavorites)
    }
    // endregion

    // region Industry tests
    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `getPersonDetails should return mapped person details`() = runTest {
        val container = fakeContainer(
            requestHandler = {
                respond(
                    content = PersonResponses.PERSON_DETAILS,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            }
        )
        val subject = createSubject(container)

        val result = subject.industry.getPersonDetails(34785)

        assertEquals(34785, result.id)
        assertEquals("Rie", result.firstName)
        assertEquals("Takahashi", result.lastName)
        assertEquals(listOf("Rieri", "Rii-chan"), result.alternativeNames)
        assertEquals(63417, result.numFavorites)
        assertEquals("https://cdn.myanimelist.net/images/voiceactors/3/86541.jpg", result.mainPicture?.medium)
        assertEquals("1994-02-27", result.birthday.toString())
        assertEquals("Birthplace: Saitama Prefecture, Japan<br />\r\nBlood Type: A", result.more)
    }

    // endregion
}
