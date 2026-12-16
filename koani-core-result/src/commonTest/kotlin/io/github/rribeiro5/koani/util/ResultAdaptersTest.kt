package io.github.rribeiro5.koani.util

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ResultAdaptersTest {

    @Test
    fun `resultOf should return success when block succeeds`() {
        val result = resultOf { "success" }

        assertTrue(result.isSuccess)
        assertEquals("success", result.getOrNull())
    }

    @Test
    fun `resultOf should return failure when block throws exception`() {
        val exception = IllegalStateException("Something went wrong")
        val result = resultOf<String> { throw exception }

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `resultOf should rethrow CancellationException`() {
        val cancellationException = CancellationException("Cancelled")

        val thrown = assertFailsWith<CancellationException> {
            resultOf<String> { throw cancellationException }
        }

        assertEquals(cancellationException, thrown)
    }

    @Test
    fun `suspendResultOf should return success when suspend block succeeds`() = runTest {
        val result = suspendResultOf { "suspend success" }

        assertTrue(result.isSuccess)
        assertEquals("suspend success", result.getOrNull())
    }

    @Test
    fun `suspendResultOf should return failure when suspend block throws exception`() = runTest {
        val exception = RuntimeException("Suspend failure")
        val result = suspendResultOf<String> { throw exception }

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `suspendResultOf should rethrow CancellationException`() = runTest {
        val cancellationException = CancellationException("Suspend cancelled")

        val thrown = assertFailsWith<CancellationException> {
            suspendResultOf<String> { throw cancellationException }
        }

        assertEquals(cancellationException, thrown)
    }
}
