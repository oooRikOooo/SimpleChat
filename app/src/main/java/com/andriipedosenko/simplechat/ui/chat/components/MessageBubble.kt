package com.andriipedosenko.simplechat.ui.chat.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.TextDirectionHeuristicsCompat.FIRSTSTRONG_LTR
import androidx.core.text.TextDirectionHeuristicsCompat.FIRSTSTRONG_RTL
import com.andriipedosenko.simplechat.R
import com.andriipedosenko.simplechat.ui.chat.model.MessageUi
import com.andriipedosenko.simplechat.ui.theme.Ink
import com.andriipedosenko.simplechat.ui.theme.Pink
import com.andriipedosenko.simplechat.ui.theme.ReceivedBubble
import kotlin.math.roundToInt

private val BubbleRadius = 18.dp
private val SquareCorner = 0.dp
private val TextPadding = 14.dp
private val TickWidth = 14.dp
private val TickGap = 4.dp
private const val MAX_WIDTH_FRACTION = 0.78f

// The tick sits at the end of the text, in the bottom corner on that side. A corner that is rounded needs more room
// than the square one (sent bubbles have a square bottom-right corner), so the tick is inset further from it.
private val SquareCornerInset = 6.dp
private val RoundedCornerInset = 10.dp

/**
 * The side is physical, not directional: mine stays right and Sarah's left in RTL too, so the shape and
 * alignment use absolute corners. Each message picks its own text direction from its first strong character, and the
 * tick is pinned to the bottom corner at the end of that text; the text is padded so it never runs under the tick.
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
    val textRtl = message.text.isRtl(fallback = LocalLayoutDirection.current == LayoutDirection.Rtl)
    val tickInset = if (textRtl) RoundedCornerInset else SquareCornerInset
    val endPadding = if (mine) tickInset + TickWidth + TickGap else TextPadding // the side the text ends on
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
                text = message.text,
                color = if (mine) Color.White else Ink,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                style = LocalTextStyle.current.copy(
                    textDirection = if (textRtl) TextDirection.Rtl else TextDirection.Ltr,
                ),
                modifier = Modifier.absolutePadding(
                    left = if (textRtl) endPadding else TextPadding,
                    top = 10.dp,
                    right = if (textRtl) TextPadding else endPadding,
                    bottom = 10.dp,
                ),
            )
            if (mine) {
                Image(
                    painter = painterResource(R.drawable.ic_tick),
                    contentDescription = null,
                    modifier = Modifier
                        .align(if (textRtl) AbsoluteAlignment.BottomLeft else AbsoluteAlignment.BottomRight)
                        .absolutePadding(left = tickInset, right = tickInset, bottom = 4.dp),
                )
            }
        }
    }
}

/** The platform's own first-strong-character rule (what [TextDirection.Content] uses); [fallback] if none. */
private fun String.isRtl(fallback: Boolean): Boolean {
    val heuristic = if (fallback) FIRSTSTRONG_RTL else FIRSTSTRONG_LTR
    return heuristic.isRtl(this, 0, length)
}

/** Caps the width at a share of the available width, without the subcomposition BoxWithConstraints costs per row. */
private fun Modifier.maxWidthFraction(fraction: Float): Modifier = layout { measurable, constraints ->
    val limit = (constraints.maxWidth * fraction).roundToInt()
    val placeable = measurable.measure(constraints.copy(maxWidth = limit))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}
