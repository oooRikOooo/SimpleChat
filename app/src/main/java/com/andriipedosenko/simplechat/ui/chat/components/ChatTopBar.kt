package com.andriipedosenko.simplechat.ui.chat.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andriipedosenko.simplechat.R
import com.andriipedosenko.simplechat.ui.theme.Ink

private val TouchTarget = 44.dp

/** Content is pinned to the top of the bar, below the status bar. */
@Composable
fun ChatTopBar(onBackClick: () -> Unit, onMoreClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp)
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .height(68.dp)
            .padding(horizontal = 4.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        BarButton(R.drawable.ic_back, R.string.back, onBackClick)
        Box(Modifier.height(TouchTarget), contentAlignment = Alignment.Center) {
            SarahAvatar(34.dp, contentDescription = null)
        }
        Box(Modifier.weight(1f).height(TouchTarget).padding(start = 6.dp), Alignment.CenterStart) {
            Text(
                text = stringResource(R.string.contact_name),
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.semantics { heading() },
            )
        }
        BarButton(R.drawable.ic_more, R.string.more_options, onMoreClick)
    }
}

@Composable
private fun BarButton(@DrawableRes icon: Int, @StringRes description: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(TouchTarget)) {
        Icon(painterResource(icon), stringResource(description), tint = Color.Unspecified)
    }
}
