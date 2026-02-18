package com.nutrisport.shared.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.component.dialog.CountryPickerDialog
import com.nutrisport.shared.domain.Country

@Composable
fun ProfileForm(
    modifier: Modifier = Modifier,
    firstNameField: ProfileField,
    lastNameField: ProfileField,
    emailField: ProfileField,
    cityField: ProfileField,
    postalCodeField: ProfileField,
    addressField: ProfileField,
    phoneNumberField: ProfileField,
    selectedCountry: Country,
    onCountrySelected: (Country) -> Unit,
) = Box {
    var selectedCountry by remember { mutableStateOf(selectedCountry) }
    var showCountryPickerDialog by remember { mutableStateOf(false) }
    val onCountryFieldClick: () -> Unit =
        remember { { showCountryPickerDialog = !showCountryPickerDialog } }

    AnimatedVisibility(
        visible = showCountryPickerDialog,
    ) {
        CountryPickerDialog(
            selectedCountry = selectedCountry,
            onDismiss = { showCountryPickerDialog = false },
            onCountrySelected = { newCountry ->
                showCountryPickerDialog = false
                selectedCountry = newCountry
                onCountrySelected(newCountry)
            }
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .verticalScroll(state = rememberScrollState())
            .imePadding(),
    ) {
        ProfileTextField(
            field = firstNameField,
            label = "First name*",
        )

        ProfileTextField(
            field = lastNameField,
            label = "Last name*",
        )

        ProfileTextField(
            field = emailField,
            label = "Email*",
        )

        ProfileTextField(
            field = cityField,
            label = "City*",
        )

        ProfileTextField(
            field = postalCodeField,
            label = "Postal code*",
        )

        ProfileTextField(
            field = addressField,
            label = "Address*",
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(
                space = 12.dp,
                alignment = Alignment.Start,
            ),
            verticalAlignment = Alignment.Bottom,
        ) {
            AlertTextField(
                text = selectedCountry.text,
                icon = selectedCountry.flag,
                onClick = onCountryFieldClick,
            )
            ProfileTextField(
                field = phoneNumberField,
                label = "Phone number*",
            )
        }
    }
}
