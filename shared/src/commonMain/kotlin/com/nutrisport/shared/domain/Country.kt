package com.nutrisport.shared.domain

import com.nutrisport.shared.Resources
import org.jetbrains.compose.resources.DrawableResource

enum class Country(
    val dialCode: Int,
    val code: String,
    val flag: DrawableResource,
) {
    India(
        dialCode = +91,
        code = "IN",
        flag = Resources.Flag.India
    ),
    USA(
        dialCode = +1,
        code = "US",
        flag = Resources.Flag.USA,
    ),
    Serbia(
        dialCode = +381,
        code = "RS",
        flag = Resources.Flag.Serbia,
    );

    val dialCodeString: String get() = "+${dialCode}"
    val text: String get() = "+$dialCode ($name)"
}

fun List<Country>.filterByQuery(query: CharSequence) = filter { country ->
    country.name.contains(query, ignoreCase = true) ||
            country.code.contains(query, ignoreCase = true) ||
            country.dialCodeString.contains(query, ignoreCase = true) ||
            country.text.contains(query, ignoreCase = true)
}