package io.github.rribeiro5.koani.industry.service

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.di.KtorRequestMock
import io.github.rribeiro5.koani.http.fakeHttpClient
import io.github.rribeiro5.koani.industry.dto.PersonResponses
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalKoaniApi::class)
class KtorIndustryServiceTest {

    private fun createSubject(requestHandler: KtorRequestMock) = KtorIndustryService(
        httpClient = fakeHttpClient(requestHandler = requestHandler)
    )

    @Test
    fun `getPersonDetails should return person details`() = runTest {
        val subject = createSubject {
            respond(
                content = PersonResponses.PERSON_DETAILS,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }

        val result = subject.getPersonDetails(personId = 34785, fields = null)

        assertEquals(34785, result.id)
        assertEquals("Rie", result.firstName)
        assertEquals("Takahashi", result.lastName)
        assertEquals(63417, result.numFavorites)
    }

}
