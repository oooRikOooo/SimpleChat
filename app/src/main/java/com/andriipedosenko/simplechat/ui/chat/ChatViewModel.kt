package com.andriipedosenko.simplechat.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.andriipedosenko.simplechat.common.runSuspendCatching
import com.andriipedosenko.simplechat.data.repository.ChatRepository
import com.andriipedosenko.simplechat.domain.model.Sender
import com.andriipedosenko.simplechat.ui.chat.model.ChatItemUi
import com.andriipedosenko.simplechat.ui.chat.model.toChatItemsUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository,
    clock: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    private val _actions = Channel<ChatAction>(Channel.BUFFERED)
    val actions: Flow<ChatAction> = _actions.receiveAsFlow()

    // A send asks for a fresh paging generation: it starts at the newest message instead of refreshing around the
    // viewport, which is what makes the jump to the latest message reliable from far up a long list.
    private val restartRequests = MutableSharedFlow<Unit>()

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: Flow<PagingData<ChatItemUi>> = restartRequests
        .onStart { emit(Unit) } // the first generation
        .flatMapLatest { repository.messages }
        .map { it.toChatItemsUi(clock.zone) }
        .cachedIn(viewModelScope)

    fun onEvent(event: ChatEvent) {
        when (event) {
            is ChatEvent.DraftChanged -> _state.update { it.copy(draft = event.text) }
            ChatEvent.SendClicked -> send()
            ChatEvent.ChangeSenderClicked -> _state.update {
                it.copy(sender = if (it.sender == Sender.ME) Sender.OTHER else Sender.ME)
            }
            ChatEvent.LoadDemoClicked -> viewModelScope.launch { repository.addDemoConversation() }
            ChatEvent.AddDebugMessagesClicked ->
                viewModelScope.launch { repository.addDebugMessages(DEBUG_MESSAGE_COUNT) }
        }
    }

    private fun send() {
        val current = _state.value
        val text = current.draft.trim()
        if (text.isEmpty()) return
        _state.update { it.copy(draft = "") }
        viewModelScope.launch {
            runSuspendCatching { repository.send(text, current.sender) }
                .onSuccess { id ->
                    restartRequests.emit(Unit)
                    _actions.send(ChatAction.ScrollToLatest(id))
                }
                .onFailure {
                    // Give the text back unless the user has already started typing something else.
                    _state.update { if (it.draft.isEmpty()) it.copy(draft = text) else it }
                    _actions.send(ChatAction.SendFailed)
                }
        }
    }

    private companion object {
        const val DEBUG_MESSAGE_COUNT = 10_000
    }
}
