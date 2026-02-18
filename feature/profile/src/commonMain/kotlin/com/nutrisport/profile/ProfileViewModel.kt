package com.nutrisport.profile

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.shared.component.ProfileField
import com.nutrisport.shared.component.setText
import com.nutrisport.shared.domain.Country
import com.nutrisport.shared.domain.Customer
import com.nutrisport.shared.domain.PhoneNumber
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: CustomerRepository,
) : ViewModel() {
    lateinit var currentUserId: String
        private set
    lateinit var country: Country
        private set

    var isUpdating: Boolean by mutableStateOf(false)
        private set

    val isFormValid: Boolean by derivedStateOf {
        firstNameValidator(firstNameField.text) == null &&
        lastNameValidator(lastNameField.text) == null &&
        cityValidator(cityField.text) == null &&
        postalCodeValidator(postalCodeField.text) == null &&
        addressValidator(addressField.text) == null &&
        phoneNumberValidator(phoneNumberField.text) == null
    }

    val firstNameField = ProfileField(
        validator = ::firstNameValidator,
    )
    val lastNameField = ProfileField(
        validator = ::lastNameValidator,
    )
    val emailField = ProfileField(
        enabled = false,
    )
    val cityField = ProfileField(
        validator = ::cityValidator,
    )
    val postalCodeField = ProfileField(
        validator = ::postalCodeValidator,
        keyboardType = KeyboardType.Number,
    )
    val addressField = ProfileField(
        validator = ::addressValidator,
    )
    val phoneNumberField = ProfileField(
        validator = ::phoneNumberValidator,
        keyboardType = KeyboardType.Number,
        imeAction = ImeAction.Done,
    )

    var screenState: RequestState<Unit> by mutableStateOf(RequestState.Loading)
        private set

    fun onCountrySelected(newCountry: Country) {
        if (newCountry == country) return
        country = newCountry
    }

    fun firstNameValidator(firstName: String): String? {
        if (firstName.isBlank()) return "First name is required."
        return null
    }

    fun lastNameValidator(lastName: String): String? {
        if (lastName.isBlank()) return "Last name is required."
        return null
    }

    fun cityValidator(city: String): String? {
        if (city.isBlank()) return "City is required."
        return null
    }

    fun postalCodeValidator(postalCode: String): String? {
        if (postalCode.isBlank()) return "Postal code is required."
        return null
    }

    fun addressValidator(address: String): String? {
        if (address.isBlank()) return "Address is required."
        return null
    }

    fun phoneNumberValidator(phoneNumber: String): String? {
        if (phoneNumber.isBlank()) return "Phone number is required."
        return null
    }

    fun updateProfile(
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            isUpdating = true
            repository.updateCustomer(
                existCustomer = updatedCustomer,
                onError = onError,
                onSuccess = onSuccess,
            )
            isUpdating = false
        }
    }

    private val updatedCustomer: Customer
        get() = Customer(
            id = currentUserId,
            firstName = firstNameField.text,
            lastName = lastNameField.text,
            email = emailField.text,
            city = cityField.text,
            postalCode = postalCodeField.text,
            address = addressField.text,
            phoneNumber = PhoneNumber(
                dialCode = country.dialCode,
                number = phoneNumberField.text,
            ),
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.readCustomerFlow().collectLatest { data ->
                if (data.isSuccess()) {
                    val fetchedCustomer = data.getSuccessData()
                    bindCustomerData(fetchedCustomer)
                    screenState = RequestState.Success(Unit)
                } else if (data.isError()) {
                    screenState = RequestState.Error(data.getErrorMessage())
                }
            }
        }
    }

    private fun bindCustomerData(newCustomer: Customer) {
        currentUserId = newCustomer.id
        firstNameField.setText(newCustomer.firstName)
        lastNameField.setText(newCustomer.lastName)
        emailField.setText(newCustomer.email)
        cityField.setText(newCustomer.city)
        postalCodeField.setText(newCustomer.postalCode)
        addressField.setText(newCustomer.address)
        phoneNumberField.setText(newCustomer.phoneNumber?.number)
        country = newCustomer.country ?: Country.India
    }
}