package com.andriipedosenko.simplechat.ui.chat.model

import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.andriipedosenko.simplechat.domain.model.ChatItem
import com.andriipedosenko.simplechat.domain.model.GapSize
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import com.andriipedosenko.simplechat.domain.rules.separatorBetween
import java.time.ZoneId
import java.util.Locale

data class MessageUi(val id: Long, val text: String, val isMine: Boolean)

/** One row of the chat list as the UI draws it. */
sealed interface ChatItemUi {
    /** Stable key for the lazy list. */
    val key: String

    data class Bubble(val message: MessageUi) : ChatItemUi {
        override val key = "m${message.id}"
    }

    data class Gap(val size: GapSize, val anchorId: Long) : ChatItemUi {
        override val key = "g$anchorId"
    }

    /** Section title such as "Thursday 11:59": [day] is shown bold, [time] regular. */
    data class SectionHeader(val day: String, val time: String, val anchorId: Long) : ChatItemUi {
        override val key = "s$anchorId"
    }
}

fun Message.toUi() = MessageUi(id, text, isMine = sender == Sender.ME)

fun ChatItem.toUi(formatter: HeaderFormatter): ChatItemUi = when (this) {
    is ChatItem.Bubble -> ChatItemUi.Bubble(message.toUi())
    is ChatItem.Gap -> ChatItemUi.Gap(size, anchorId)
    is ChatItem.SectionBreak -> ChatItemUi.SectionHeader(
        day = formatter.day(timestamp),
        time = formatter.time(timestamp),
        anchorId = anchorId,
    )
}

/**
 * Turns a newest-first page stream into UI rows: wraps messages as bubbles, inserts the gap and section rules
 * between neighbours ("newer" is the item before, "older" the one after) and formats the headers.
 */
fun PagingData<Message>.toChatItemsUi(zone: ZoneId, locale: Locale = Locale.getDefault()): PagingData<ChatItemUi> {
    val formatter = HeaderFormatter(zone, locale) // built once per paging generation, not once per item
    return map<Message, ChatItem> { ChatItem.Bubble(it) } // common supertype so separators can be inserted
        .insertSeparators { newer, older -> separatorBetween(newer.message(), older.message()) }
        .map { it.toUi(formatter) }
}

private fun ChatItem?.message(): Message? = (this as? ChatItem.Bubble)?.message
