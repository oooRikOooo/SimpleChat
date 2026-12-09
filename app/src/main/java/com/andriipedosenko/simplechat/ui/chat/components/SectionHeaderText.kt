package com.andriipedosenko.simplechat.ui.chat.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andriipedosenko.simplechat.ui.chat.model.ChatItemUi
import com.andriipedosenko.simplechat.ui.theme.Muted
import com.andriipedosenko.simplechat.ui.theme.SectionDay

@Composable
fun SectionHeaderText(header: ChatItemUi.SectionHeader, modifier: Modifier = Modifier) {
    // Mulish has no Arabic glyphs, and its bold weight does not carry over to the fallback font; the system font
    // family has a real bold Arabic face.
    val dayFont = if (Locale.current.language == "ar") FontFamily.Default else null
    Box(modifier.fillMaxWidth().padding(top = 18.dp, bottom = 10.dp), Alignment.Center) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontFamily = dayFont, fontWeight = FontWeight.Bold, color = SectionDay)) {
                    append(header.day)
                }
                append(" ${header.time}")
            },
            color = Muted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
    }
}
