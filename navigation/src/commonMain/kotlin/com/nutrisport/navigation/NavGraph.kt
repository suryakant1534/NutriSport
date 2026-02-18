package com.nutrisport.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.nutrisport.auth.AuthScreen
import com.nutrisport.category.CategoryScreen
import com.nutrisport.checkout.CheckoutScreen
import com.nutrisport.home.HomeGraphRoute
import com.nutrisport.make_payment.MakePaymentScreen
import com.nutrisport.payment_completed.PaymentCompleted
import com.nutrisport.product_details.ProductDetailsScreen
import com.nutrisport.profile.ProfileScreen
import com.nutrisport.shared.Constants
import com.nutrisport.shared.navigation.HomeRoute
import com.nutrisport.shared.navigation.Route
import com.nutrisport.verification_payment.VerificationPaymentScreen
import com.surya.admin_panel.AdminPanelScreen
import com.surya.manage_product.ManageProductScreen
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SetupNavGraph(
    startDestination: Route = Route.Auth,
) {
    val navController = rememberNavController()
    DeepLinkListener(navController)

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {

        composable<Route.Auth> {
            AuthScreen(
                viewModel = koinViewModel()
            ) {
                navController.navigate(Route.Home()) {
                    popUpTo<Route.Auth> { inclusive = true }
                }
            }
        }

        composable<Route.Home> {
            HomeGraphRoute(
                route = it.toRoute<Route.Home>().route,
                viewModel = koinViewModel(),
                navigateToAuth = {
                    navController.navigate(Route.Auth) {
                        popUpTo<Route.Home> { inclusive = true }
                    }
                },
                navigateToProfile = {
                    navController.navigate(Route.Profile)
                },
                navigateToAdminPanel = {
                    navController.navigate(Route.AdminPanel)
                },
                navigateToProductDetails = { productId ->
                    navController.navigate(Route.ProductDetails(productId))
                },
                navigateToCheckout = { cartItemsIds ->
                    navController.navigate(Route.Checkout(cartItemsIds))
                },
                navigateToCategory = { category ->
                    navController.navigate(Route.Category(category.name))
                },
            )
        }

        composable<Route.Profile> {
            ProfileScreen(
                viewModel = koinViewModel(),
                navigateToBack = navController::navigateUp,
            )
        }

        composable<Route.AdminPanel> {
            AdminPanelScreen(
                viewModel = koinViewModel(),
                navigateToBack = navController::navigateUp,
                navigateToManageProduct = { productId ->
                    navController.navigate(Route.ManageProduct(productId))
                }
            )
        }

        composable<Route.ManageProduct> { backStackEntry ->
            ManageProductScreen(
                viewModel = koinViewModel {
                    parametersOf(
                        backStackEntry.toRoute<Route.ManageProduct>().productId
                    )
                },
                navigateToBack = navController::navigateUp,
                photoPicker = koinInject(),
            )
        }

        composable<Route.ProductDetails> { backStackEntry ->
            ProductDetailsScreen(
                viewModel = koinViewModel {
                    parametersOf(
                        backStackEntry.toRoute<Route.ProductDetails>().productId
                    )
                },
                navigateToBack = navController::navigateUp,
                goToCart = { navController.navigate(Route.Home(HomeRoute.Cart.route)) },
            )
        }

        composable<Route.Category> { backStackEntry ->
            CategoryScreen(
                viewModel = koinViewModel {
                    parametersOf(
                        backStackEntry.toRoute<Route.Category>().category
                    )
                },
                navigateToBack = navController::navigateUp,
                navigateToProductDetails = { productId ->
                    navController.navigate(Route.ProductDetails(productId))
                }
            )
        }

        composable<Route.Checkout> { backStackEntry ->
            CheckoutScreen(
                viewModel = koinViewModel {
                    parametersOf(
                        backStackEntry.toRoute<Route.Checkout>().cartItemsIds,
                    )
                },
                navigateToBack = navController::navigateUp,
                navigateToPaymentCompleted = { success, message ->
                    navController.navigate(Route.PaymentCompleted(success, message)) {
                        popUpTo<Route.Checkout> { inclusive = true }
                    }
                },
                navigateToMakePayment = { payerActionUrl ->
                    navController.navigate(Route.MakePayment(payerActionUrl))
                }
            )
        }

        composable<Route.PaymentCompleted> { backStackEntry ->
            backStackEntry.toRoute<Route.PaymentCompleted>().run {
                PaymentCompleted(
                    success = success,
                    message = message,
                    onBack = {
                        navController.navigate(Route.Home()) {
                            popUpTo<Route.Home> { inclusive = true }
                        }
                    }
                )
            }
        }

        composable<Route.MakePayment> { backStackEntry ->
            val payerActionUrl = backStackEntry.toRoute<Route.MakePayment>().payerActionUrl

            MakePaymentScreen(
                payerActionUrl = payerActionUrl,
                intent = koinInject(),
            )
        }

        composable<Route.VerificationPayment>(
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "${Constants.APP_URL}paypal?success={success}&token={token}"
                }
            ),
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<Route.VerificationPayment>()

            VerificationPaymentScreen(
                viewModel = koinViewModel {
                    parametersOf(route.success, route.token)
                },
                navigateToPaymentCompleted = { success, message ->
                    navController.navigate(Route.PaymentCompleted(success, message))
                }
            )
        }
    }
}
