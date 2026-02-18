package com.nutrisport.shared

import androidx.compose.ui.graphics.Color

object Alpha {
    const val FULL = 1f
    const val HALF = .5f
    const val DISABLED = .38f
    const val TEN_PERCENT = .1f
    const val TWENTY_PERCENT = .2f
    const val ZERO = 0f
}

val Color.full: Color
    get() = copy(alpha = Alpha.FULL)

val Color.half: Color
    get() = copy(alpha = Alpha.HALF)

val Color.disabled: Color
    get() = copy(alpha = Alpha.DISABLED)

val Color.tenPercent: Color
    get() = copy(alpha = Alpha.TEN_PERCENT)

val Color.twentyPercent: Color
    get() = copy(alpha = Alpha.TWENTY_PERCENT)

val Color.zero: Color
    get() = copy(alpha = Alpha.ZERO)