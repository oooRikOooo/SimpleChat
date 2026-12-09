package com.andriipedosenko.simplechat.ui.chat.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.andriipedosenko.simplechat.domain.model.GapSize
import com.andriipedosenko.simplechat.ui.chat.model.ChatItemUi

private val GapSize.height: Dp
    get() = when (this) {
        GapSize.Small -> 4.dp
        GapSize.Regular -> 12.dp
    }

/** Index 0 is the newest item; the reversed layout draws it at the bottom. */
@Composable
fun MessageList(
    chatItems: LazyPagingItems<ChatItemUi>,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        state = listState,
        reverseLayout = true,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        items(
            count = chatItems.itemCount,
            key = chatItems.itemKey { it.key },
            contentType = chatItems.itemContentType { it::class },
        ) { index ->
            // A null item is a placeholder that is still loading: draw nothing for it.
            when (val item = chatItems[index]) {
                is ChatItemUi.Bubble -> MessageBubble(item.message)
                is ChatItemUi.Gap -> Spacer(Modifier.height(item.size.height))
                is ChatItemUi.SectionHeader -> SectionHeaderText(item)
                null -> Unit
            }
        }
    }
}
