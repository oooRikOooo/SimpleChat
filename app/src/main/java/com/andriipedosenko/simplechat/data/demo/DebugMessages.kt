package com.andriipedosenko.simplechat.data.demo

import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import java.time.Instant
import kotlin.random.Random

private const val GAP_KINDS = 4
private const val SECOND = 1_000L
private const val MINUTE = 60 * SECOND
private const val MAX_SMALL_GAP = 30 * SECOND
private const val MAX_BIG_GAP = 3 * 60 * MINUTE
private val WORDS = listOf(
    "Sounds good", "Haha", "Really?", "On my way", "Ok", "See you soon", "No worries", "Let's do it",
)

/**
 * Generates [count] messages that are all older than [olderThan], newest first, each at least a second before the
 * previous one. Mostly seconds apart (small gaps), sometimes minutes or hours (regular gaps and section headers).
 * Ids are left for Room to assign.
 */
fun generateDebugMessages(count: Int, olderThan: Instant, random: Random): List<Message> {
    var time = olderThan.toEpochMilli()
    return List(count) {
        time -= random.nextGapMillis()
        Message(
            id = 0,
            text = WORDS.random(random),
            sender = Sender.entries.random(random),
            timestamp = Instant.ofEpochMilli(time),
        )
    }
}

private fun Random.nextGapMillis(): Long =
    if (nextInt(GAP_KINDS) == 0) nextLong(MINUTE, MAX_BIG_GAP) else nextLong(SECOND, MAX_SMALL_GAP)
