package com.nutrisport.shared.component.dialog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.BorderSecondary
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconWhite
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.SurfaceSecondary
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.VoidCallback
import com.nutrisport.shared.VoidCallbackWithParam
import com.nutrisport.shared.body
import com.nutrisport.shared.component.CustomTextField
import com.nutrisport.shared.component.ErrorCard
import com.nutrisport.shared.disabled
import com.nutrisport.shared.domain.Country
import com.nutrisport.shared.domain.filterByQuery
import com.nutrisport.shared.half
import org.jetbrains.compose.resources.painterResource

@Composable
fun CountryPickerDialog(
    selectedCountry: Country,
    onDismiss: VoidCallback? = null,
    onCountrySelected: VoidCallbackWithParam<Country>? = null,
) {
    var selectedCountry by remember { mutableStateOf(selectedCountry) }
    val countries = remember { Country.entries.toList() }
    val filteredCountries = remember {
        mutableStateListOf<Country>().apply { addAll(countries) }
    }

    val query = remember { TextFieldState() }

    LaunchedEffect(query.text) {
        if (filteredCountries.isNotEmpty()) filteredCountries.clear()
        filteredCountries.addAll(
            elements = if (query.text.isBlank()) countries else countries.filterByQuery(query.text)
        )
    }

    AlertDialog(
        containerColor = Surface,
        onDismissRequest = { onDismiss?.invoke() },
        properties = DialogProperties(
            dismissOnClickOutside = false,
        ),
        confirmButton = {
            TextButton(
                enabled = onCountrySelected != null,
                onClick = { onCountrySelected?.invoke(selectedCountry) },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = TextSecondary,
                    disabledContentColor = TextSecondary.disabled,
                ),
            ) {
                Text(
                    text = "Confirm",
                    fontSize = FontSize.Medium,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
        modifier = Modifier.padding(horizontal = 16.dp),
        dismissButton = {
            TextButton(
                enabled = onDismiss != null,
                onClick = { onDismiss?.invoke() },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = TextPrimary.half,
                ),
            ) {
                Text(
                    text = "Cancel",
                    fontSize = FontSize.Medium,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
        title = {
            Text(
                text = "Select a Country",
                color = TextPrimary,
                fontSize = FontSize.ExtraMedium,
                fontFamily = body(),
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .height(300.dp)
                    .fillMaxWidth(),
            ) {
                val focusRequester = remember { FocusRequester() }
                val focusManager = LocalFocusManager.current

                CustomTextField(
                    state = query,
                    placeholder = "Search Country",
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    onKeyboardAction = { _ ->
                        focusManager.clearFocus()
                    },
                    modifier = Modifier.focusRequester(focusRequester)
                )
                AnimatedContent(targetState = filteredCountries.isEmpty()) { hasNoResults ->
                    if (hasNoResults) ErrorCard("No Country Found.") else LazyColumn(
                        modifier = Modifier.weight(weight = 1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = filteredCountries,
                            key = { it.ordinal },
                            contentType = { Country::class },
                        ) { country ->
                            CountryPickerItem(
                                country = country,
                                isSelected = country == selectedCountry,
                                onSelect = { selectedCountry = it }
                            )
                        }
                    }
                }
            }
        },
    )
}


@Composable
private fun CountryPickerItem(
    country: Country,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    shape: Shape = RoundedCornerShape(size = 6.dp),
    onSelect: VoidCallbackWithParam<Country>? = null,
) {
    val saturation = remember { Animatable(initialValue = if (isSelected) 1f else 0f) }
    val animatedColor by animateColorAsState(
        targetValue = if (isSelected) BorderSecondary else BorderIdle
    )

    LaunchedEffect(isSelected) {
        saturation.animateTo(if (isSelected) 1f else 0f)
    }

    val colorMatrix = remember { ColorMatrix() }
    LaunchedEffect(saturation.value) {
        colorMatrix.setToSaturation(saturation.value)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(enabled = onSelect != null) { onSelect?.invoke(country) }
            .border(width = 1.dp, color = animatedColor, shape = shape)
            .padding(all = 10.dp),
    ) {
        Image(
            modifier = Modifier.size(14.dp),
            painter = painterResource(country.flag),
            contentDescription = "Country Flag",
            colorFilter = ColorFilter.colorMatrix(colorMatrix)
        )
        Text(
            text = country.text,
            modifier = Modifier.weight(weight = 1f),
            color = TextPrimary,
            fontSize = FontSize.Small,
            fontFamily = body(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Selector(isSelected)
    }
}


@Composable
private fun Selector(isSelected: Boolean = false) {
    val animatedBackgroundColor by animateColorAsState(
        targetValue = if (isSelected) SurfaceSecondary else SurfaceLighter
    )

    val animatedBorderColor by animateColorAsState(
        targetValue = if (isSelected) BorderSecondary else BorderIdle
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(animatedBackgroundColor)
            .border(width = 1.dp, color = animatedBorderColor, shape = CircleShape)
    ) {
        AnimatedVisibility(
            visible = isSelected
        ) {
            Icon(
                modifier = Modifier.size(14.dp),
                painter = painterResource(Resources.Icon.Checkmark),
                contentDescription = "Checkmark Icon",
                tint = IconWhite,
            )
        }
    }
}