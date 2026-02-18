package com.nutrisport.shared.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Auth : Route

    @Serializable
    data class Home(
        val route: String = HomeRoute.ProductsOverview.route,
    ) : Route

    @Serializable
    data object Profile : Route

    @Serializable
    data object AdminPanel : Route

    @Serializable
    data class ManageProduct(
        val productId: String? = null,
    ) : Route

    @Serializable
    data class ProductDetails(
        val productId: String,
    ) : Route

    @Serializable
    data class Category(
        val category: String,
    ) : Route

    @Serializable
    data class Checkout(
        val cartItemsIds: List<String>,
    ) : Route

    @Serializable
    data class PaymentCompleted(
        val success: Boolean,
        val message: String? = null,
    ) : Route

    @Serializable
    data class MakePayment(
        val payerActionUrl: String,
    ) : Route

    @Serializable
    data class VerificationPayment(
        val success: Boolean,
        val token: String,
    ) : Route
}