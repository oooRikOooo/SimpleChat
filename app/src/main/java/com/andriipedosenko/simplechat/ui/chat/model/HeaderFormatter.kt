package com.andriipedosenko.simplechat.ui.chat.model

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Builds the two section-header formatters once per paging generation instead of once per item. */
class HeaderFormatter(zone: ZoneId, locale: Locale) {
    private val dayFormat = DateTimeFormatter.ofPattern("EEEE", locale).withZone(zone)
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", locale).withZone(zone)

    fun day(instant: Instant): String = dayFormat.format(instant)

    fun time(instant: Instant): String = timeFormat.format(instant)
}
