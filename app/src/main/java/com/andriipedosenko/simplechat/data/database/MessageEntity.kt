package com.andriipedosenko.simplechat.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import java.time.Instant

@Entity(tableName = "messages", indices = [Index("timestamp", "id")])
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val sender: Sender,
    /** Epoch milliseconds (UTC). */
    val timestamp: Long,
)

fun MessageEntity.toDomain() = Message(id, text, sender, Instant.ofEpochMilli(timestamp))

fun Message.toEntity() = MessageEntity(id, text, sender, timestamp.toEpochMilli())
