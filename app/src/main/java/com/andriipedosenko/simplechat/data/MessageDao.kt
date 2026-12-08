package com.andriipedosenko.simplechat.data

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
    suspend fun insert(message: MessageEntity)
}
