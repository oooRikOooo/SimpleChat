package com.andriipedosenko.simplechat.data.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

class DemoConversationTest {

    private val clock = Clock.fixed(Instant.parse("2026-03-18T10:00:00Z"), ZoneOffset.UTC)

    private fun deltas(clock: Clock) =
        DemoConversation.messages(clock).zipWithNext { a, b -> Duration.between(a.timestamp, b.timestamp) }

    /** The latest group is the one after the single break of more than an hour. */
    private fun latestGroupStart(clock: Clock): Instant {
        val messages = DemoConversation.messages(clock)
        return messages[deltas(clock).indexOfFirst { it > Duration.ofHours(1) } + 1].timestamp
    }

    @Test
    fun `messages are in chronological order and in the past`() {
        val messages = DemoConversation.messages(clock)

        assertEquals(messages.sortedBy { it.timestamp }, messages)
        assertTrue(messages.all { it.timestamp < clock.instant() })
    }

    @Test
    fun `has exactly one break of more than an hour, between two groups`() {
        val breaks = deltas(clock).count { it > Duration.ofHours(1) }

        assertEquals(1, breaks)
    }

    @Test
    fun `latest group starts at 11-59 three days ago`() {
        assertEquals(Instant.parse("2026-03-15T11:59:00Z"), latestGroupStart(clock))
    }

    @Test
    fun `contains a quick pair from one sender and a pair from different senders`() {
        val pairs = DemoConversation.messages(clock).zipWithNext()
        val quick = Duration.ofSeconds(20)

        assertTrue(pairs.any { (a, b) -> a.sender == b.sender && Duration.between(a.timestamp, b.timestamp) < quick })
        assertTrue(pairs.any { (a, b) -> a.sender != b.sender })
    }

    @Test
    fun `uses the clock zone for the time of day`() {
        val zoned = Clock.fixed(clock.instant(), ZoneId.of("Asia/Tokyo"))

        val start = latestGroupStart(zoned).atZone(zoned.zone)

        assertEquals(11, start.hour)
        assertEquals(59, start.minute)
    }
}
