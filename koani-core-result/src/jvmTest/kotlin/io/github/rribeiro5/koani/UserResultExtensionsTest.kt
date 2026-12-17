package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.user.User
import io.github.rribeiro5.koani.user.UserField
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class UserResultExtensionsTest {

    @Test
    fun `getUserDetailsWithResult delegates all parameters`() = runTest {
        val userClient = mockk<KoaniClient.User>()
        val fields = listOf(UserField.NAME, UserField.PICTURE)
        val expected = mockk<User>()
        coEvery { userClient.getUserDetails(userName = "someone", fields = fields) } returns expected

        assertSame(
            expected,
            userClient.getUserDetailsWithResult(userName = "someone", fields = fields).getOrThrow(),
        )

        coVerify(exactly = 1) {
            userClient.getUserDetails(userName = "someone", fields = fields)
        }
    }

    @Test
    fun `getUserDetailsWithResult returns delegate exception as failure`() = runTest {
        val userClient = mockk<KoaniClient.User>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { userClient.getUserDetails() } throws exception

        val result = userClient.getUserDetailsWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getUserDetailsWithResult propagates cancellation`() = runTest {
        val userClient = mockk<KoaniClient.User>()
        val exception = CancellationException("Cancelled")
        coEvery { userClient.getUserDetails() } throws exception

        val thrown = assertFailsWith<CancellationException> { userClient.getUserDetailsWithResult() }

        assertSame(exception, thrown)
    }
}
