package com.andriipedosenko.simplechat.ui.chat

import android.widget.Toast
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.andriipedosenko.simplechat.R
import com.andriipedosenko.simplechat.ui.chat.components.ChatEmptyState
import com.andriipedosenko.simplechat.ui.chat.components.ChatSheet
import com.andriipedosenko.simplechat.ui.chat.components.ChatTopBar
import com.andriipedosenko.simplechat.ui.chat.components.MessageInput
import com.andriipedosenko.simplechat.ui.chat.components.MessageList
import com.andriipedosenko.simplechat.ui.chat.components.ScrollToLatestButton
import com.andriipedosenko.simplechat.ui.chat.model.ChatItemUi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

/** The list counts as scrolled away once more than a message plus its separator is out of sight. */
private const val SCROLLED_AWAY_THRESHOLD = 2
private const val NEAR_LATEST_THRESHOLD = 10
private const val NEW_ITEM_TIMEOUT_MILLIS = 2_000L

@Composable
fun ChatRoute(viewModel: ChatViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val items = viewModel.messages.collectAsLazyPagingItems()
    val listState = rememberLazyListState()
    val context = LocalContext.current

    LaunchedEffect(viewModel, items, listState) {
        viewModel.actions.collect { action ->
            when (action) {
                is ChatAction.ScrollToLatest -> {
                    // A send restarts the paging stream at its head, which takes a moment: wait until the sent
                    // message (or a newer one) is the head, with a timeout as a safety net, then scroll.
                    withTimeoutOrNull(NEW_ITEM_TIMEOUT_MILLIS.milliseconds) {
                        snapshotFlow { items.newestMessageId() }.first { it >= action.messageId }
                    }
                    listState.scrollToLatest()
                }
                ChatAction.SendFailed -> Toast.makeText(context, R.string.send_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    ChatScreen(state = state, items = items, listState = listState, onEvent = viewModel::onEvent)
}

/** Reads the snapshot because peek(0) throws while the list is still empty; -1 means nothing is loaded yet. */
private fun LazyPagingItems<ChatItemUi>.newestMessageId(): Long =
    (itemSnapshotList.firstOrNull() as? ChatItemUi.Bubble)?.message?.id ?: -1L

/** Index 0 is the newest message. Animating across many items would crawl, so only a short way is animated. */
private suspend fun LazyListState.scrollToLatest() {
    if (firstVisibleItemIndex > NEAR_LATEST_THRESHOLD) scrollToItem(0) else animateScrollToItem(0)
}

@Composable
fun ChatScreen(
    state: ChatState,
    items: LazyPagingItems<ChatItemUi>,
    listState: LazyListState,
    onEvent: (ChatEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scrolledAway by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > SCROLLED_AWAY_THRESHOLD }
    }

    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        ChatTopBar(
            onBackClick = { backDispatcher?.onBackPressed() },
            onMoreClick = { sheetOpen = true },
            modifier = Modifier.zIndex(1f),
        )
        Box(Modifier.weight(1f)) {
            MessageList(items, listState, Modifier.fillMaxSize())
            if (items.loadState.refresh is LoadState.NotLoading && items.itemCount == 0) {
                ChatEmptyState(Modifier.fillMaxSize())
            }
            ScrollToLatestButton(
                visible = scrolledAway,
                onClick = { scope.launch { listState.scrollToLatest() } },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp),
            )
        }
        MessageInput(
            draft = state.draft,
            sender = state.sender,
            canSend = state.canSend,
            onDraftChange = { onEvent(ChatEvent.DraftChanged(it)) },
            onSend = { onEvent(ChatEvent.SendClicked) },
            modifier = Modifier.zIndex(1f),
        )
    }

    if (sheetOpen) {
        ChatSheet(
            sender = state.sender,
            onChangeSender = { onEvent(ChatEvent.ChangeSenderClicked) },
            onAddDebugMessages = { onEvent(ChatEvent.AddDebugMessagesClicked) },
            onLoadDemo = { onEvent(ChatEvent.LoadDemoClicked) },
            onDismiss = { sheetOpen = false },
        )
    }
}
