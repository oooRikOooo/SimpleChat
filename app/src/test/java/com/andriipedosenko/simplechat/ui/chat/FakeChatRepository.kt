package com.andriipedosenko.simplechat.ui.chat

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.andriipedosenko.simplechat.data.repository.ChatRepository
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import kotlinx.coroutines.flow.Flow

class FakeChatRepository(stored: List<Message> = emptyList()) : ChatRepository {

    /** Records "load" each time a paging generation starts loading. */
    val events = mutableListOf<String>()
    val sent = mutableListOf<Pair<String, Sender>>()
    var demoRequests = 0
    var sendError: Throwable? = null
    private var nextId = 1L
    val debugRequests = mutableListOf<Int>()

    // A real Pager (not PagingData.from): asSnapshot hangs on a cachedIn flow of static PagingData.
    override val messages: Flow<PagingData<Message>> =
        Pager(PagingConfig(pageSize = PAGE_SIZE, initialLoadSize = PAGE_SIZE)) {
            events += "load"
            ListPagingSource(stored)
        }.flow

    override suspend fun send(text: String, sender: Sender): Long {
        sendError?.let { throw it }
        sent += text to sender
        return nextId++
    }

    override suspend fun addDemoConversation() {
        demoRequests++
    }

    override suspend fun addDebugMessages(count: Int) {
        debugRequests += count
    }

    /** Serves [data] (newest first) in pages by offset, so more than one page can be exercised. */
    private class ListPagingSource(private val data: List<Message>) : PagingSource<Int, Message>() {
        override fun getRefreshKey(state: PagingState<Int, Message>): Int? = null

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Message> {
            val start = params.key ?: 0
            val end = minOf(start + params.loadSize, data.size)
            return LoadResult.Page(data.subList(start, end), prevKey = null, nextKey = end.takeIf { it < data.size })
        }
    }

    private companion object {
        const val PAGE_SIZE = 40
    }
}
