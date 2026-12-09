package com.andriipedosenko.simplechat.ui.chat

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.andriipedosenko.simplechat.domain.model.ChatItem
import com.andriipedosenko.simplechat.domain.model.Message
import com.andriipedosenko.simplechat.domain.model.Sender
import com.andriipedosenko.simplechat.domain.rules.separatorBetween
import com.andriipedosenko.simplechat.ui.chat.model.ChatItemUi
import com.andriipedosenko.simplechat.ui.chat.model.HeaderFormatter
import com.andriipedosenko.simplechat.ui.chat.model.toUi
import com.andriipedosenko.simplechat.ui.theme.SimpleChatTheme
import kotlinx.coroutines.flow.flowOf
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

private const val SCROLLED_INDEX = 6

// Newest first. The same shape serves both languages: three short bursts from Sarah, a long
// wrapping message of mine, and a two-day pause that triggers a section header.
private val Senders = listOf(
    Sender.OTHER, Sender.OTHER, Sender.OTHER, Sender.ME, Sender.OTHER, Sender.ME, Sender.OTHER, Sender.OTHER,
)
private val SecondsFromThursday = listOf(250L, 245L, 240L, 180L, 120L, 60L, 0L, -172_800L)
private val Thursday = Instant.parse("2026-01-08T11:59:00Z")

private val EnglishLines = listOf(
    "The last one went on for hours",
    "Actually just about to go shopping, got any recommendations for a good shoe shop? I'm a fashion disaster",
    "Nothing much",
    "What are you up to today?",
    "Ok cool!",
    "Does 7pm work for you? I've got to go pick up my little brother first from a party",
    "Yeh for sure that works. What time do you think?",
    "Wowsa sounds fun",
)

private val ArabicLines = listOf(
    "المرة الأخيرة استغرقت ساعات",
    "في الحقيقة سأذهب للتسوق الآن، هل لديك اقتراح لمتجر أحذية جيد؟ أنا كارثة في الموضة",
    "لا شيء مميز",
    "ما خطتك لليوم؟",
    "حسناً، رائع!",
    "هل الساعة 7 مساءً مناسبة لك؟ يجب أن أمرّ لأخذ أخي الصغير من حفلة أولاً",
    "أكيد، هذا مناسب. ما رأيك في أي ساعة؟",
    "يا سلام، تبدو ممتعة",
)

private fun sampleItems(lines: List<String>, locale: Locale): List<ChatItemUi> {
    val formatter = HeaderFormatter(ZoneOffset.UTC, locale)
    val messages = lines.indices.map { i ->
        Message(i.toLong(), lines[i], Senders[i], Thursday.plusSeconds(SecondsFromThursday[i]))
    }
    return messages.flatMapIndexed { i, message ->
        listOfNotNull(ChatItem.Bubble(message), separatorBetween(message, messages.getOrNull(i + 1)))
    }.map { it.toUi(formatter) }
}

private val EnglishItems = sampleItems(EnglishLines, Locale.ENGLISH)
private val ArabicItems = sampleItems(ArabicLines, Locale.forLanguageTag("ar"))

@Composable
private fun PreviewChat(
    items: List<ChatItemUi>,
    state: ChatState,
    rtl: Boolean = false,
    firstVisibleIndex: Int = 0,
) {
    val direction = if (rtl) LayoutDirection.Rtl else LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        SimpleChatTheme {
            ChatScreen(
                state = state,
                items = flowOf(PagingData.from(items)).collectAsLazyPagingItems(),
                listState = rememberLazyListState(firstVisibleIndex),
                onEvent = {},
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 844, showBackground = true)
private annotation class ChatPreview

@ChatPreview
@Composable
private fun TypedTextPreview() {
    PreviewChat(EnglishItems, ChatState(draft = "Hey, Sara looks great"))
}

@ChatPreview
@Composable
private fun SendingAsSarahPreview() {
    PreviewChat(EnglishItems, ChatState(sender = Sender.OTHER))
}

@ChatPreview
@Composable
private fun ScrolledPreview() {
    PreviewChat(EnglishItems, ChatState(), firstVisibleIndex = SCROLLED_INDEX)
}

@ChatPreview
@Composable
private fun EmptyPreview() {
    PreviewChat(emptyList(), ChatState())
}

@Preview(widthDp = 390, heightDp = 844, showBackground = true, locale = "ar")
private annotation class ArabicChatPreview

@ArabicChatPreview
@Composable
private fun ArabicTypedTextPreview() {
    PreviewChat(ArabicItems, ChatState(draft = "مرحباً، تبدو سارة رائعة"), rtl = true)
}

@ArabicChatPreview
@Composable
private fun ArabicSendingAsSarahPreview() {
    PreviewChat(ArabicItems, ChatState(sender = Sender.OTHER), rtl = true)
}

@ArabicChatPreview
@Composable
private fun ArabicScrolledPreview() {
    PreviewChat(ArabicItems, ChatState(), rtl = true, firstVisibleIndex = SCROLLED_INDEX)
}

@ArabicChatPreview
@Composable
private fun ArabicEmptyPreview() {
    PreviewChat(emptyList(), ChatState(), rtl = true)
}
