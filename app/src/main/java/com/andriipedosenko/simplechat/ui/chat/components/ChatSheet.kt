package com.andriipedosenko.simplechat.ui.chat.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andriipedosenko.simplechat.R
import com.andriipedosenko.simplechat.domain.model.Sender
import com.andriipedosenko.simplechat.ui.theme.Ink
import com.andriipedosenko.simplechat.ui.theme.Muted
import com.andriipedosenko.simplechat.ui.theme.Scrim
import com.andriipedosenko.simplechat.ui.theme.SheetHandle
import kotlinx.coroutines.launch

private val SheetCorner = 20.dp
private val HandleHeight = 4.dp

/** Runs the chosen action, then slides the sheet away before reporting [onDismiss]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatSheet(
    sender: Sender,
    onChangeSender: () -> Unit,
    onAddDebugMessages: () -> Unit,
    onLoadDemo: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var chosen by remember { mutableStateOf(false) } // rows stay tappable while the sheet slides away
    fun choose(action: () -> Unit) {
        if (chosen) return
        chosen = true
        action()
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner),
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Scrim,
        dragHandle = {
            Box(
                Modifier
                    .padding(vertical = 10.dp)
                    .size(36.dp, HandleHeight)
                    .background(SheetHandle, RoundedCornerShape(HandleHeight / 2)),
            )
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SheetRow(
                icon = R.drawable.ic_swap,
                title = R.string.change_sender,
                subtitle = if (sender == Sender.ME) R.string.change_sender_to_sarah else R.string.change_sender_to_me,
                onClick = { choose(onChangeSender) },
            )
            SheetRow(
                icon = R.drawable.ic_database,
                title = R.string.add_debug_messages,
                subtitle = R.string.add_debug_messages_hint,
                onClick = { choose(onAddDebugMessages) },
            )
            SheetRow(
                icon = R.drawable.ic_chat,
                title = R.string.load_demo,
                subtitle = R.string.load_demo_hint,
                onClick = { choose(onLoadDemo) },
            )
        }
    }
}

@Composable
private fun SheetRow(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes subtitle: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = Color.Unspecified)
        Column {
            Text(stringResource(title), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(subtitle), color = Muted, fontSize = 12.sp)
        }
    }
}
