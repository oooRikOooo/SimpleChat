package com.andriipedosenko.simplechat.domain.model

import java.time.Instant

data class Message(
    val id: Long,
    val text: String,
    val sender: Sender,
    val timestamp: Instant,
)
