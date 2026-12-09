package com.andriipedosenko.simplechat.domain.rules

import com.andriipedosenko.simplechat.domain.model.ChatItem
import com.andriipedosenko.simplechat.domain.model.GapSize
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.Instant

class ChatSeparatorsTest {

    private val base = Instant.parse("2024-01-04T02:59:00Z")

    private fun message(id: Long, sender: Sender, timestamp: Instant) =
        Message(id = id, text = "m$id", sender = sender, timestamp = timestamp)

    private fun older(sender: Sender = Sender.ME) = message(1, sender, base)

    private fun newer(after: Duration, sender: Sender = Sender.ME) = message(2, sender, base.plus(after))

    @Test
    fun `returns null when both messages are null`() {
        assertNull(separatorBetween(null, null))
    }

    @Test
    fun `returns null at the newest end of the list`() {
        assertNull(separatorBetween(null, older()))
    }

    @Test
    fun `oldest message gets a section break`() {
        val oldest = older()

        assertEquals(ChatItem.SectionBreak(oldest.timestamp, oldest.id), separatorBetween(oldest, null))
    }

    @Test
    fun `gap just over one hour gives a section break`() {
        val result = separatorBetween(newer(Duration.ofHours(1).plusSeconds(1)), older())

        assertEquals(ChatItem.SectionBreak(base.plus(Duration.ofHours(1)).plusSeconds(1), 2), result)
    }

    @Test
    fun `exactly one hour gives a regular gap`() {
        val result = separatorBetween(newer(Duration.ofHours(1)), older())

        assertEquals(ChatItem.Gap(GapSize.Regular, 2), result)
    }

    @Test
    fun `same sender under 20 seconds gives a small gap`() {
        val result = separatorBetween(newer(Duration.ofSeconds(19)), older())

        assertEquals(ChatItem.Gap(GapSize.Small, 2), result)
    }

    @Test
    fun `same sender at exactly 20 seconds gives a regular gap`() {
        val result = separatorBetween(newer(Duration.ofSeconds(20)), older())

        assertEquals(ChatItem.Gap(GapSize.Regular, 2), result)
    }

    @Test
    fun `different senders give a regular gap even one second apart`() {
        val result = separatorBetween(newer(Duration.ofSeconds(1), Sender.OTHER), older(Sender.ME))

        assertEquals(ChatItem.Gap(GapSize.Regular, 2), result)
    }

    @Test
    fun `gap and break are anchored to the newer message id`() {
        val gap = separatorBetween(newer(Duration.ofSeconds(5)), older()) as ChatItem.Gap
        val sectionBreak = separatorBetween(newer(Duration.ofHours(2)), older()) as ChatItem.SectionBreak

        assertEquals(2, gap.anchorId)
        assertEquals(2, sectionBreak.anchorId)
    }
}
