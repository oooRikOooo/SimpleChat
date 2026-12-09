package com.andriipedosenko.simplechat.data.database

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MessageDao {

    /** Newest first, so a reversed list shows the latest message at the bottom. */
    @Query("SELECT * FROM messages ORDER BY timestamp DESC, id DESC")
    fun pagingSource(): PagingSource<Int, MessageEntity>

    @Insert
    suspend fun insert(message: MessageEntity): Long

    /** Room runs a multi-row insert in a single transaction. */
    @Insert
    suspend fun insertAll(messages: List<MessageEntity>)

    @Query("SELECT MIN(timestamp) FROM messages")
    suspend fun oldestTimestamp(): Long?
}
