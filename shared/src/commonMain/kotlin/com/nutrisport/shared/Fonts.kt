package com.nutrisport.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import nutrisport.shared.generated.resources.Res
import nutrisport.shared.generated.resources.bebas_neue_regular
import nutrisport.shared.generated.resources.roboto_condensed_medium
import nutrisport.shared.generated.resources.roboto_regular
import org.jetbrains.compose.resources.Font

@Composable
fun bebasNeueFontFamily() = FontFamily(
    Font(Res.font.bebas_neue_regular)
)

@Composable
fun robotoCondensedFontFamily() = FontFamily(
    Font(Res.font.roboto_condensed_medium)
)

@Composable
fun robotoFontFamily() = FontFamily(
    Font(Res.font.roboto_regular)
)

@Composable
fun body() = robotoFontFamily()

@Composable
fun title() = robotoCondensedFontFamily()

@Composable
fun display() = bebasNeueFontFamily()

object FontSize {
    val ExtraSmall = 10.sp
    val Small = 12.sp
    val Regular = 14.sp
    val ExtraRegular = 16.sp
    val Medium = 18.sp
    val ExtraMedium = 20.sp
    val Large = 30.sp
    val ExtraLarge = 40.sp
}