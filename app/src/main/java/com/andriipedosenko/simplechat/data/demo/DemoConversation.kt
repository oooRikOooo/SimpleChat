package com.andriipedosenko.simplechat.data.demo

import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import com.andriipedosenko.simplechat.domain.model.Sender.ME
import com.andriipedosenko.simplechat.domain.model.Sender.OTHER
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalTime

/** The demo conversation, oldest first, positioned relative to [clock]. Ids are left for Room to assign. */
object DemoConversation {

    private data class Line(val sender: Sender, val text: String, val afterPrevious: Duration)

    private val earlier = listOf(
        Line(OTHER, "Hey! Are we still on for this week?", Duration.ZERO),
        Line(ME, "Definitely, I was about to text you", Duration.ofMinutes(2)),
        Line(OTHER, "Great, let me check my schedule", Duration.ofSeconds(40)),
        Line(OTHER, "Wowsa sounds fun", Duration.ofSeconds(12)),
    )

    private val latest = listOf(
        Line(OTHER, "Yeh for sure that works. What time do you think?", Duration.ZERO),
        Line(
            ME,
            "Does 7pm work for you? I've got to go pick up my little brother first from a party",
            Duration.ofSeconds(35),
        ),
        Line(OTHER, "Ok cool!", Duration.ofSeconds(25)),
        Line(ME, "What are you up to today?", Duration.ofMinutes(1)),
        Line(OTHER, "Nothing much", Duration.ofSeconds(45)),
        Line(
            OTHER,
            "Actually just about to go shopping, got any recommendations for a good shoe shop? I'm a fashion disaster",
            Duration.ofSeconds(8),
        ),
        Line(OTHER, "The last one went on for hours", Duration.ofSeconds(6)),
    )

    fun messages(clock: Clock): List<Message> {
        val latestStart = clock.instant().atZone(clock.zone)
            .minusDays(3)
            .with(LocalTime.of(11, 59))
            .toInstant()
        val earlierStart = latestStart.minus(Duration.ofHours(16))
        return earlier.timeline(earlierStart) + latest.timeline(latestStart)
    }

    private fun List<Line>.timeline(start: Instant): List<Message> {
        var time = start
        return map { line ->
            time += line.afterPrevious
            Message(id = 0, text = line.text, sender = line.sender, timestamp = time)
        }
    }
}
