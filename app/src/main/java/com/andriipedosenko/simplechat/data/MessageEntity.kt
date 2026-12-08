package com.andriipedosenko.simplechat.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.andriipedosenko.simplechat.domain.Sender

@Entity(tableName = "messages", indices = [Index("timestamp")])
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val sender: Sender,
    /** Epoch milliseconds (UTC). */
    val timestamp: Long,
)
