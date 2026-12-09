package com.andriipedosenko.simplechat.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.cancellation.CancellationException

class CoroutinesTest {

    @Test
    fun `returns the value on success`() {
        assertEquals(Result.success(42), runSuspendCatching { 42 })
    }

    @Test
    fun `wraps an ordinary exception in a failed result`() {
        val error = IllegalStateException("boom")

        val result = runSuspendCatching { throw error }

        assertSame(error, result.exceptionOrNull())
    }

    @Test
    fun `rethrows cancellation instead of swallowing it`() {
        val thrown = runCatching { runSuspendCatching { throw CancellationException("cancelled") } }

        assertTrue(thrown.exceptionOrNull() is CancellationException)
    }
}
