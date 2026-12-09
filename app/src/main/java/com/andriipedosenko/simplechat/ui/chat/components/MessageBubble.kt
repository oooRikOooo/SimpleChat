package com.andriipedosenko.simplechat.ui.chat.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andriipedosenko.simplechat.R
import com.andriipedosenko.simplechat.ui.chat.model.MessageUi
import com.andriipedosenko.simplechat.ui.theme.Ink
import com.andriipedosenko.simplechat.ui.theme.Pink
import com.andriipedosenko.simplechat.ui.theme.ReceivedBubble
import kotlin.math.roundToInt

private val BubbleRadius = 18.dp
private val SquareCorner = 0.dp
private const val TICK_ID = "tick"
private const val MAX_WIDTH_FRACTION = 0.78f

// Empty placeholder that keeps the last line of text clear of the tick drawn on top. The tick sits further from the
// edge on the left (right-to-left text), where the rounded corner would otherwise crowd it, so it needs more room.
private fun tickSpace(width: TextUnit) = mapOf(
    TICK_ID to InlineTextContent(
        Placeholder(width, height = 14.sp, placeholderVerticalAlign = PlaceholderVerticalAlign.TextBottom),
    ) {},
)

private val TickSpaceRight = tickSpace(10.sp)
private val TickSpaceLeft = tickSpace(14.sp)

/**
 * The side is physical, not directional: mine stays right and Sarah's left in RTL too, so the shape and
 * alignment use absolute corners. Text direction follows each message's content, and the tick sits at the end of
 * the text.
 */
@Composable
fun MessageBubble(message: MessageUi, modifier: Modifier = Modifier) {
    val mine = message.isMine
    val shape = AbsoluteRoundedCornerShape(
        topLeft = BubbleRadius,
        topRight = BubbleRadius,
        bottomLeft = if (mine) BubbleRadius else SquareCorner,
        bottomRight = if (mine) SquareCorner else BubbleRadius,
    )
    val layoutRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // Each message picks its own text direction; until laid out, assume the layout direction.
    var textRtl by remember(message.text) { mutableStateOf(layoutRtl) }
    val description = stringResource(if (mine) R.string.message_sent else R.string.message_received, message.text)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = description },
        contentAlignment = if (mine) AbsoluteAlignment.CenterRight else AbsoluteAlignment.CenterLeft,
    ) {
        Box(
            Modifier
                .maxWidthFraction(MAX_WIDTH_FRACTION)
                .background(if (mine) Pink else ReceivedBubble, shape),
        ) {
            Text(
                text = buildAnnotatedString {
                    append(message.text)
                    if (mine) appendInlineContent(TICK_ID)
                },
                inlineContent = if (textRtl) TickSpaceLeft else TickSpaceRight,
                color = if (mine) Color.White else Ink,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                style = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
                onTextLayout = {
                    textRtl = it.getParagraphDirection(message.text.lastIndex) == ResolvedTextDirection.Rtl
                },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
            if (mine) {
                Image(
                    painter = painterResource(R.drawable.ic_tick),
                    contentDescription = null,
                    modifier = Modifier
                        .align(if (textRtl) AbsoluteAlignment.BottomLeft else AbsoluteAlignment.BottomRight)
                        .absolutePadding(left = if (textRtl) 10.dp else 6.dp, top = 4.dp, right = 6.dp, bottom = 4.dp),
                )
            }
        }
    }
}

/** Caps the width at a share of the available width, without the subcomposition BoxWithConstraints costs per row. */
private fun Modifier.maxWidthFraction(fraction: Float): Modifier = layout { measurable, constraints ->
    val limit = (constraints.maxWidth * fraction).roundToInt()
    val placeable = measurable.measure(constraints.copy(maxWidth = limit))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}
