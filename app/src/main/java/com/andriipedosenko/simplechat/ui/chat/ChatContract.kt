package com.andriipedosenko.simplechat.ui.chat

import com.andriipedosenko.simplechat.domain.model.Sender

data class ChatState(
    val draft: String = "",
    val sender: Sender = Sender.ME,
) {
    val canSend: Boolean get() = draft.isNotBlank()
}

sealed interface ChatEvent {
    data class DraftChanged(val text: String) : ChatEvent
    data object SendClicked : ChatEvent
    data object ChangeSenderClicked : ChatEvent
    data object LoadDemoClicked : ChatEvent
    data object AddDebugMessagesClicked : ChatEvent
}

sealed interface ChatAction {
    /** Scroll to the newest message once the sent message with this id has reached the list. */
    data class ScrollToLatest(val messageId: Long) : ChatAction

    data object SendFailed : ChatAction
}
