package com.nutrisport.shared.extension

import androidx.compose.foundation.text.input.TextFieldState

fun TextFieldState.getString(): String {
    return text.toString()
}

fun TextFieldState.setText(value: String) = edit {
    replace(
        start = 0,
        end = length,
        text = value,
    )
}