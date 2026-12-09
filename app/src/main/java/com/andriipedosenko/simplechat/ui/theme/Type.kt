package com.andriipedosenko.simplechat.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.andriipedosenko.simplechat.R

// One variable font file covers every weight; Arabic glyphs fall back to the system font.
@OptIn(ExperimentalTextApi::class)
val Mulish = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Bold, FontWeight.ExtraBold).map { weight ->
        Font(R.font.mulish, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
    },
)

private val Defaults = Typography()

val Typography = Typography(
    bodyLarge = Defaults.bodyLarge.copy(fontFamily = Mulish),
    bodyMedium = Defaults.bodyMedium.copy(fontFamily = Mulish),
    bodySmall = Defaults.bodySmall.copy(fontFamily = Mulish),
    titleMedium = Defaults.titleMedium.copy(fontFamily = Mulish),
    labelSmall = Defaults.labelSmall.copy(fontFamily = Mulish),
)
