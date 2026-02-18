package com.nutrisport.shared.domain

import kotlinx.serialization.Serializable

@Serializable
data class Customer(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val city: String? = null,
    val postalCode: String? = null,
    val address: String? = null,
    val phoneNumber: PhoneNumber? = null,
    val cart: MutableList<CartItem> = mutableListOf(),
) {
    val country: Country?
        get() = Country.entries.firstOrNull { country -> country.dialCode == phoneNumber?.dialCode }
}

@Serializable
data class PhoneNumber(
    val dialCode: Int = 0,
    val number: String = "",
)