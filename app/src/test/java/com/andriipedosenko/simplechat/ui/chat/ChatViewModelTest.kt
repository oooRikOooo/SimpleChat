package com.andriipedosenko.simplechat.ui.chat

import androidx.paging.testing.asSnapshot
import app.cash.turbine.test
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import com.andriipedosenko.simplechat.ui.chat.model.ChatItemUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val repository = FakeChatRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repo: FakeChatRepository = repository) = ChatViewModel(repo, Clock.systemUTC())

    @Test
    fun `send trims the draft, clears it and records the sender`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(ChatEvent.DraftChanged("  hello  "))

        viewModel.onEvent(ChatEvent.SendClicked)

        assertEquals(listOf("hello" to Sender.ME), repository.sent)
        assertEquals("", viewModel.state.value.draft)
    }

    @Test
    fun `send asks the UI to scroll to the latest message`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(ChatEvent.DraftChanged("hello"))

        viewModel.actions.test {
            viewModel.onEvent(ChatEvent.SendClicked)

            assertEquals(ChatAction.ScrollToLatest(messageId = 1), awaitItem())
        }
    }

    @Test
    fun `a failed send gives the draft back and asks the UI to report it`() = runTest {
        repository.sendError = IllegalStateException("disk full")
        val viewModel = viewModel()
        viewModel.onEvent(ChatEvent.DraftChanged("hello"))

        viewModel.actions.test {
            viewModel.onEvent(ChatEvent.SendClicked)

            assertEquals(ChatAction.SendFailed, awaitItem())
        }
        assertEquals("hello", viewModel.state.value.draft)
    }

    @Test
    fun `blank draft sends nothing and emits no action`() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(ChatEvent.DraftChanged("   "))

        viewModel.actions.test {
            viewModel.onEvent(ChatEvent.SendClicked)

            expectNoEvents()
        }
        assertEquals(emptyList<Pair<String, Sender>>(), repository.sent)
        assertEquals("   ", viewModel.state.value.draft)
    }

    @Test
    fun `change sender toggles the sender and the next send uses it`() = runTest {
        val viewModel = viewModel()

        viewModel.state.test {
            assertEquals(Sender.ME, awaitItem().sender)
            viewModel.onEvent(ChatEvent.ChangeSenderClicked)
            assertEquals(Sender.OTHER, awaitItem().sender)
            viewModel.onEvent(ChatEvent.ChangeSenderClicked)
            assertEquals(Sender.ME, awaitItem().sender)
            viewModel.onEvent(ChatEvent.ChangeSenderClicked)
            assertEquals(Sender.OTHER, awaitItem().sender)
        }

        viewModel.onEvent(ChatEvent.DraftChanged("hi from Sarah"))
        viewModel.onEvent(ChatEvent.SendClicked)

        assertEquals(listOf("hi from Sarah" to Sender.OTHER), repository.sent)
    }

    @Test
    fun `load demo event asks the repository for the demo conversation`() {
        val viewModel = viewModel()

        viewModel.onEvent(ChatEvent.LoadDemoClicked)

        assertEquals(1, repository.demoRequests)
    }

    @Test
    fun `debug event requests 10000 messages`() {
        val viewModel = viewModel()

        viewModel.onEvent(ChatEvent.AddDebugMessagesClicked)

        assertEquals(listOf(10_000), repository.debugRequests)
    }

    @Test
    fun `messages keep every bubble in newest first order`() = runTest {
        val stored = listOf(
            message(3, Sender.OTHER, "2026-03-15T12:00:30Z"),
            message(2, Sender.ME, "2026-03-15T12:00:10Z"),
            message(1, Sender.OTHER, "2026-03-15T09:00:00Z"),
        )

        val items = viewModel(FakeChatRepository(stored)).messages.asSnapshot {}

        val bubbleIds = items.filterIsInstance<ChatItemUi.Bubble>().map { it.message.id }
        assertEquals(listOf(3L, 2L, 1L), bubbleIds)
    }

    @Test
    fun `a send restarts the paging stream so it begins at the newest message again`() = runTest {
        val repo = FakeChatRepository(listOf(message(1, Sender.ME, "2026-03-15T09:00:00Z")))
        val viewModel = viewModel(repo)

        viewModel.messages.test {
            awaitItem()
            assertEquals(1, repo.events.count { it == "load" })

            viewModel.onEvent(ChatEvent.DraftChanged("hello"))
            viewModel.onEvent(ChatEvent.SendClicked)

            awaitItem()
            assertEquals(2, repo.events.count { it == "load" })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `messages across several pages get separators and one section header per break`() = runTest {
        // Oldest first: ids 1..45, a minute apart, with a two hour pause before id 21; 45 follows 44 by 10 seconds
        // from the same sender. That is more than one page of 40 bubbles.
        val base = Instant.parse("2026-03-10T08:00:00Z")
        fun time(id: Int): Instant = when {
            id == COUNT -> time(id - 1).plusSeconds(10)
            id >= PAUSE_BEFORE -> base.plusSeconds(id * 60L).plus(Duration.ofHours(2))
            else -> base.plusSeconds(id * 60L)
        }
        val newestFirst = (COUNT downTo 1).map { id ->
            Message(id.toLong(), "m$id", if (id % 2 == 0 || id == COUNT) Sender.ME else Sender.OTHER, time(id))
        }

        val items = viewModel(FakeChatRepository(newestFirst)).messages.asSnapshot { scrollTo(index = 2 * COUNT - 1) }

        // Every bubble is followed by its separator towards the older neighbour; the oldest one by a header.
        val expected = (COUNT downTo 1).flatMap { id ->
            listOf(
                "m$id",
                when (id) {
                    COUNT -> "g$id:Small"
                    PAUSE_BEFORE, 1 -> "s$id"
                    else -> "g$id:Regular"
                },
            )
        }
        assertEquals(expected, items.map { it.shape() })
    }

    private fun ChatItemUi.shape() = when (this) {
        is ChatItemUi.Bubble -> "m${message.id}"
        is ChatItemUi.Gap -> "g$anchorId:$size"
        is ChatItemUi.SectionHeader -> "s$anchorId"
    }

    private fun message(id: Long, sender: Sender, time: String) = Message(id, "m$id", sender, Instant.parse(time))

    private companion object {
        const val COUNT = 45
        const val PAUSE_BEFORE = 21
    }
}
