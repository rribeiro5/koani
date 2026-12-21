package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.industry.PersonField
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class IndustryTest : BaseIntegrationTest() {

    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `get industry person details`() = runIntegrationTest { client ->
        val person = performRequest {
            client.industry.getPersonDetails(
                personId = 34785,
                fields = listOf(PersonField.FIRST_NAME, PersonField.BIRTHDAY)
            )
        }

        assertEquals(34785, person.id)
        assertNotNull(person.firstName)
        assertNotNull(person.birthday)
    }
}
