package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.industry.Person
import io.github.rribeiro5.koani.industry.PersonField
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

@OptIn(ExperimentalKoaniApi::class)
class IndustryResultExtensionsTest {

    @Test
    fun `getPersonDetailsWithResult delegates all parameters`() = runTest {
        val industry = mockk<KoaniClient.Industry>()
        val fields = listOf(PersonField.FIRST_NAME, PersonField.BIRTHDAY)
        val expected = mockk<Person>()
        coEvery { industry.getPersonDetails(personId = 34785, fields = fields) } returns expected

        assertSame(
            expected,
            industry.getPersonDetailsWithResult(personId = 34785, fields = fields).getOrThrow(),
        )

        coVerify(exactly = 1) {
            industry.getPersonDetails(personId = 34785, fields = fields)
        }
    }

    @Test
    fun `getPersonDetailsWithResult returns delegate exception as failure`() = runTest {
        val industry = mockk<KoaniClient.Industry>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { industry.getPersonDetails(34785) } throws exception

        val result = industry.getPersonDetailsWithResult(34785)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getPersonDetailsWithResult propagates cancellation`() = runTest {
        val industry = mockk<KoaniClient.Industry>()
        val exception = CancellationException("Cancelled")
        coEvery { industry.getPersonDetails(34785) } throws exception

        val thrown = assertFailsWith<CancellationException> { industry.getPersonDetailsWithResult(34785) }

        assertSame(exception, thrown)
    }
}
