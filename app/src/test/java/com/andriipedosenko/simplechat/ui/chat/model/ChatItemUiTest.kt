package com.andriipedosenko.simplechat.ui.chat.model

import com.andriipedosenko.simplechat.domain.model.ChatItem
import com.andriipedosenko.simplechat.domain.model.GapSize
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

class ChatItemUiTest {

    private val tokyo = ZoneId.of("Asia/Tokyo")
    private val english = HeaderFormatter(tokyo, Locale.ENGLISH)

    // Thursday 2024-01-04 11:59 in Tokyo.
    private val thursday = Instant.parse("2024-01-04T02:59:00Z")

    @Test
    fun `section break is formatted as day and time`() {
        val header = ChatItem.SectionBreak(thursday, 5).toUi(english)

        assertEquals(ChatItemUi.SectionHeader("Thursday", "11:59", 5), header)
    }

    @Test
    fun `section break converts the instant to the given zone`() {
        // 2024-01-03 15:30 UTC is already Thursday 00:30 in Tokyo.
        val header = ChatItem.SectionBreak(Instant.parse("2024-01-03T15:30:00Z"), 7).toUi(english)

        assertEquals(ChatItemUi.SectionHeader("Thursday", "00:30", 7), header)
    }

    @Test
    fun `section break day is localized for Arabic`() {
        val header = ChatItem.SectionBreak(thursday, 5).toUi(HeaderFormatter(tokyo, Locale.forLanguageTag("ar")))
            as ChatItemUi.SectionHeader

        assertNotEquals("Thursday", header.day)
    }

    @Test
    fun `gap keeps its size and anchor`() {
        val gap = ChatItem.Gap(GapSize.Small, 3).toUi(english)

        assertEquals(ChatItemUi.Gap(GapSize.Small, 3), gap)
    }

    @Test
    fun `bubble marks only my messages as mine`() {
        fun bubble(sender: Sender) =
            ChatItem.Bubble(Message(1, "hi", sender, thursday)).toUi(english)

        assertEquals(ChatItemUi.Bubble(MessageUi(1, "hi", isMine = true)), bubble(Sender.ME))
        assertEquals(ChatItemUi.Bubble(MessageUi(1, "hi", isMine = false)), bubble(Sender.OTHER))
    }
}
