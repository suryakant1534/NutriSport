package com.nutrisport.shared.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.Alpha
import com.nutrisport.shared.BorderDisabled
import com.nutrisport.shared.BorderError
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.SurfaceDarker
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.TextError
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextRequired
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.disabled
import com.nutrisport.shared.title

@Composable
fun CustomTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    helperText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    isExpanded: Boolean = false,
    onClick: VoidCallback? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    shape: Shape = RoundedCornerShape(size = 6.dp),
) {
    val borderColor by animateColorAsState(targetValue = if (isError) BorderError else BorderIdle)
    val source = remember { MutableInteractionSource() }

    onClick?.let { onClick ->
        LaunchedEffect(source) {
            source.interactions.collect {
                if (it is PressInteraction.Release) onClick()
            }
        }
    }

    OutlinedTextField(
        state = state,
        enabled = enabled,
        label = if (label == null) null else ({
            BuildLabel(label, isError, isDisabled = !enabled)
        }),
        placeholder = if (placeholder == null) null else ({
            Text(
                text = placeholder,
                modifier = Modifier.alpha(Alpha.HALF)
            )
        }),
        supportingText = if (helperText == null) null else ({
            Text(helperText)
        }),
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        isError = isError,
        lineLimits = TextFieldLineLimits.MultiLine(
            minHeightInLines = if (isExpanded) 4 else 1,
            maxHeightInLines = if (isExpanded) Int.MAX_VALUE else 1
        ),
        readOnly = readOnly,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = SurfaceLighter,
            unfocusedContainerColor = SurfaceLighter,
            disabledTextColor = TextPrimary.disabled,
            disabledContainerColor = SurfaceDarker,
            disabledPlaceholderColor = TextPrimary.disabled,
            disabledLabelColor = TextPrimary.disabled,
            selectionColors = TextSelectionColors(
                handleColor = TextSecondary,
                backgroundColor = TextSecondary,
            ),
            focusedBorderColor = borderColor,
            unfocusedBorderColor = borderColor,
            disabledBorderColor = BorderDisabled,
        ),
        modifier = modifier.fillMaxWidth(),
        interactionSource = source,
    )
}

@Composable
private fun BuildLabel(label: String, isError: Boolean, isDisabled: Boolean = false) {
    if (label.endsWith('*')) RequiredLabel(label.removeSuffix("*"), isError, isDisabled)
    else OptionalLabel(label, isError, isDisabled)
}

@Composable
private fun RequiredLabel(label: String, isError: Boolean, isDisabled: Boolean) {
    Row {
        Label(label, isError, isDisabled)
        Text(text = "*", color = TextRequired, fontFamily = title())
    }
}

@Composable
private fun OptionalLabel(label: String, isError: Boolean, isDisabled: Boolean) {
    Label(label, isError, isDisabled)
}

@Composable
private fun Label(label: String, isError: Boolean, isDisabled: Boolean) {
    val color by animateColorAsState(targetValue = if (isError) TextError else TextPrimary)

    Text(
        text = label,
        color = if (isDisabled) Color.Unspecified else color,
        fontFamily = title()
    )
}