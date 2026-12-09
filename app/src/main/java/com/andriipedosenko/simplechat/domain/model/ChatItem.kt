package com.andriipedosenko.simplechat.domain.model

import java.time.Instant

/** Vertical space between two neighbouring messages. */
enum class GapSize { Small, Regular }

/**
 * One row of the chat list as the domain sees it. The list is ordered newest first.
 * Separators are anchored to the id of the newer message they sit next to.
 */
sealed interface ChatItem {
    data class Bubble(val message: Message) : ChatItem

    data class Gap(val size: GapSize, val anchorId: Long) : ChatItem

    /** Starts a new section at [timestamp], the time of the message it sits above. */
    data class SectionBreak(val timestamp: Instant, val anchorId: Long) : ChatItem
}
