package com.andriipedosenko.simplechat.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.andriipedosenko.simplechat.data.database.MessageDao
import com.andriipedosenko.simplechat.data.database.MessageEntity
import com.andriipedosenko.simplechat.data.database.toDomain
import com.andriipedosenko.simplechat.data.database.toEntity
import com.andriipedosenko.simplechat.data.demo.DemoConversation
import com.andriipedosenko.simplechat.data.demo.generateDebugMessages
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import kotlin.random.Random

class RoomChatRepository @Inject constructor(
    private val dao: MessageDao,
    private val clock: Clock,
) : ChatRepository {

    override val messages: Flow<PagingData<Message>> =
        Pager(PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)) { dao.pagingSource() }
            .flow
            .map { data -> data.map(MessageEntity::toDomain) }

    override suspend fun send(text: String, sender: Sender): Long {
        return dao.insert(MessageEntity(text = text, sender = sender, timestamp = clock.millis()))
    }

    override suspend fun addDemoConversation() {
        dao.insertAll(DemoConversation.messages(clock).map(Message::toEntity))
    }

    override suspend fun addDebugMessages(count: Int) {
        val oldest = dao.oldestTimestamp()?.let(Instant::ofEpochMilli) ?: clock.instant()
        dao.insertAll(generateDebugMessages(count, oldest, Random).map(Message::toEntity))
    }

    private companion object {
        const val PAGE_SIZE = 40
    }
}
