package com.nutrisport.home.domain

import com.nutrisport.shared.Resources
import com.nutrisport.shared.navigation.HomeRoute
import com.nutrisport.shared.navigation.Route
import org.jetbrains.compose.resources.DrawableResource

enum class BottomBarDestination(
    val icon: DrawableResource,
    val title: String,
    val route: HomeRoute,
) {
    ProductsOverview(
        icon = Resources.Icon.Home,
        title = "Nutri Sport",
        route = HomeRoute.ProductsOverview,
    ),

    Cart(
        icon = Resources.Icon.ShoppingCart,
        title = "Cart",
        route = HomeRoute.Cart,
    ),

    Categories(
        icon = Resources.Icon.Categories,
        title = "Categories",
        route = HomeRoute.Categories,
    ),
}