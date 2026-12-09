package com.andriipedosenko.simplechat.data.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import kotlin.random.Random

class DebugMessagesTest {

    private val start = Instant.parse("2026-03-10T12:00:00Z")

    @Test
    fun `generates the requested number of messages`() {
        assertEquals(1_234, generateDebugMessages(1_234, start, Random(1)).size)
        assertEquals(emptyList<Any>(), generateDebugMessages(0, start, Random(1)))
    }

    @Test
    fun `timestamps strictly decrease and all precede the start`() {
        val timestamps = generateDebugMessages(2_000, start, Random(2)).map { it.timestamp }

        assertTrue(timestamps.first() < start)
        assertTrue(timestamps.zipWithNext().all { (newer, older) -> older < newer })
    }

    @Test
    fun `the same seed gives the same messages`() {
        assertEquals(
            generateDebugMessages(50, start, Random(3)),
            generateDebugMessages(50, start, Random(3)),
        )
    }
}
