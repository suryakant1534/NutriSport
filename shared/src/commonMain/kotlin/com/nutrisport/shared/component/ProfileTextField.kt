package com.nutrisport.shared.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

data class ProfileField(
    val state: TextFieldState = TextFieldState(),
    val enabled: Boolean = true,
    val validator: ((String) -> String?)? = null,
    val keyboardType: KeyboardType = KeyboardType.Text,
    val imeAction: ImeAction = ImeAction.Next,
) {
    val text: String
        get() = state.text.toString()
}

fun ProfileField.setText(newText: String?) {
    state.edit {
        replace(0, length, newText ?: "")
    }
}

@Composable
fun ProfileTextField(
    field: ProfileField,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(errorMessage) {
        isError = errorMessage != null
    }

    CustomTextField(
        state = field.state,
        label = label,
        enabled = field.enabled,
        isError = isError,
        keyboardOptions = KeyboardOptions(
            keyboardType = field.keyboardType,
            imeAction = field.imeAction,
        ),
        helperText = errorMessage,
        modifier = modifier.onFocusChanged { focusState ->
            if (!focusState.hasFocus) errorMessage = field.validator?.invoke(field.text)
        },
    )
}