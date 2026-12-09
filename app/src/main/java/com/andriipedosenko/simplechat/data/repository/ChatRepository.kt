package com.andriipedosenko.simplechat.data.repository

import androidx.paging.PagingData
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    /** Newest first. */
    val messages: Flow<PagingData<Message>>

    /** Returns the id of the stored message. */
    suspend fun send(text: String, sender: Sender): Long

    /** Adds the sample conversation (see DemoConversation) so the list rules can be tried. */
    suspend fun addDemoConversation()

    /** Inserts [count] generated messages older than everything stored, to exercise paging. */
    suspend fun addDebugMessages(count: Int)
}
