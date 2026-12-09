package com.andriipedosenko.simplechat.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andriipedosenko.simplechat.R
import com.andriipedosenko.simplechat.domain.model.Sender
import com.andriipedosenko.simplechat.ui.theme.GradientEnd
import com.andriipedosenko.simplechat.ui.theme.GradientStart
import com.andriipedosenko.simplechat.ui.theme.Ink
import com.andriipedosenko.simplechat.ui.theme.Mulish
import com.andriipedosenko.simplechat.ui.theme.Muted
import com.andriipedosenko.simplechat.ui.theme.OutlineGrey
import com.andriipedosenko.simplechat.ui.theme.Pink

private val BadgeRing = 2.dp
private const val GRADIENT_OVERSHOOT = 0.1f

@Composable
fun MessageInput(
    draft: String,
    sender: Sender,
    canSend: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.message_input)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadowAbove()
            .background(MaterialTheme.colorScheme.surface)
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
            .padding(top = 10.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .border(1.5.dp, if (canSend) Pink else OutlineGrey, CircleShape)
                .semantics { contentDescription = label },
            textStyle = TextStyle(fontFamily = Mulish, fontSize = 14.sp, color = Ink),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Send,
            ),
            keyboardActions = KeyboardActions(onSend = { if (canSend) onSend() }),
            singleLine = true,
            cursorBrush = SolidColor(Pink),
            decorationBox = { innerTextField ->
                Box(Modifier.fillMaxSize().padding(horizontal = 16.dp), Alignment.CenterStart) {
                    if (draft.isEmpty()) Text(label, color = Muted, fontFamily = Mulish, fontSize = 14.sp)
                    innerTextField()
                }
            },
        )
        SendButton(canSend, sender, onSend)
    }
}

@Composable
private fun SendButton(enabled: Boolean, sender: Sender, onClick: () -> Unit) {
    Box(Modifier.size(44.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (enabled) 1f else 0.4f)
                .clip(CircleShape)
                .drawBehind {
                    // Equivalent of a 160 degree CSS gradient on a square.
                    drawRect(
                        Brush.linearGradient(
                            listOf(GradientStart, GradientEnd),
                            start = Offset(size.width * 0.28f, -size.height * GRADIENT_OVERSHOOT),
                            end = Offset(size.width * 0.72f, size.height * (1 + GRADIENT_OVERSHOOT)),
                        ),
                    )
                }
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            // Start padding nudges the icon towards its tip; it flips with the layout direction.
            Icon(
                painter = painterResource(R.drawable.ic_send),
                contentDescription = stringResource(R.string.send),
                modifier = Modifier.padding(start = 3.dp),
                tint = Color.Unspecified,
            )
        }
        if (sender == Sender.OTHER) {
            SarahAvatar(
                size = 22.dp - BadgeRing * 2,
                contentDescription = stringResource(R.string.sending_as_sarah),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-8).dp)
                    .shadow(2.dp, CircleShape)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(BadgeRing),
            )
        }
    }
}

/** A soft shadow cast upwards, which the platform elevation shadow does not give. */
private fun Modifier.shadowAbove(): Modifier = drawBehind {
    val height = 10.dp.toPx()
    drawRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, Ink.copy(alpha = 0.08f)), startY = -height, endY = 0f),
        topLeft = Offset(0f, -height),
        size = Size(size.width, height),
    )
}
