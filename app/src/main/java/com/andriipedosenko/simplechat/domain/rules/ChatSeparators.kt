package com.andriipedosenko.simplechat.domain.rules

import com.andriipedosenko.simplechat.domain.model.ChatItem
import com.andriipedosenko.simplechat.domain.model.GapSize
import com.andriipedosenko.simplechat.domain.model.Message
import java.time.Duration

private val SECTION_THRESHOLD: Duration = Duration.ofHours(1)
private val SMALL_GAP_THRESHOLD: Duration = Duration.ofSeconds(20)

/**
 * Returns the separator to insert between two neighbouring messages of a newest-first list, or null for none.
 * A null [newer] is the newest end of the list, a null [older] its oldest end (which starts a section).
 */
fun separatorBetween(newer: Message?, older: Message?): ChatItem? = when {
    newer == null -> null
    older == null -> ChatItem.SectionBreak(newer.timestamp, newer.id)
    else -> {
        val elapsed = Duration.between(older.timestamp, newer.timestamp)
        when {
            elapsed > SECTION_THRESHOLD -> ChatItem.SectionBreak(newer.timestamp, newer.id)
            newer.sender == older.sender && elapsed < SMALL_GAP_THRESHOLD -> ChatItem.Gap(GapSize.Small, newer.id)
            else -> ChatItem.Gap(GapSize.Regular, newer.id)
        }
    }
}
