package com.nutrisport.shared.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface HomeRoute {
    val route: String

    @Serializable
    data object ProductsOverview : HomeRoute {
        override val route: String get() = "products_overview"
    }

    @Serializable
    data object Cart : HomeRoute {
        override val route: String get() = "cart"
    }

    @Serializable
    data object Categories : HomeRoute {
        override val route: String get() = "categories"
    }

    companion object {
        fun fromRoute(route: String): HomeRoute? {
            return when (route) {
                "products_overview" -> ProductsOverview
                "cart" -> Cart
                "categories" -> Categories
                else -> null
            }
        }
    }
}