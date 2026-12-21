package io.github.rribeiro5.koani.character.service

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.character.dto.CharacterResponses
import io.github.rribeiro5.koani.di.KtorRequestMock
import io.github.rribeiro5.koani.http.fakeHttpClient
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalKoaniApi::class)
class KtorCharacterServiceTest {

    private fun createSubject(requestHandler: KtorRequestMock) = KtorCharacterService(
        httpClient = fakeHttpClient(requestHandler = requestHandler)
    )

    @Test
    fun `getCharacterDetails should return character details`() = runTest {
        val subject = createSubject {
            respond(
                content = CharacterResponses.CHARACTER_DETAILS,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val result = subject.getCharacterDetails(characterId = 66171, fields = null)

        assertEquals(66171, result.id)
        assertEquals("Kyouko", result.firstName)
        assertEquals("Hori", result.lastName)
        assertEquals(13026, result.numFavorites)
    }

    @Test
    fun `getCharacterDetails with fields should pass fields parameter`() = runTest {
        var requestedFields: String? = null
        val subject = createSubject { request ->
            requestedFields = request.url.parameters["fields"]
            respond(
                content = CharacterResponses.CHARACTER_DETAILS,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        subject.getCharacterDetails(
            characterId = 66171,
            fields = listOf("first_name", "biography")
        )

        assertEquals("first_name,biography", requestedFields)
    }
}
