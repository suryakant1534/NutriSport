package com.nutrisport.cart

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrisport.shared.Resources
import com.nutrisport.shared.component.CartItemCard
import com.nutrisport.shared.component.InfoCard
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.util.DisplayResult

@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onError: (message: String) -> Unit,
    onSuccess: (message: String) -> Unit,
    navigateToProductDetails: (productId: String) -> Unit,
) {
    val cartItemWrapperState by viewModel.cartItemWrapperFlow.collectAsStateWithLifecycle()

    cartItemWrapperState.DisplayResult(
        modifier = Modifier.fillMaxSize(),
        transitionSpec = fadeIn() togetherWith fadeOut(),
        onLoading = ::LoadingCard,
        onIdle = {
            InfoCard(
                image = Resources.Image.Cat,
                title = "Empty Cart",
                subtitle = "Check some of our products",
            )
        },
        onError = {
            InfoCard(
                image = Resources.Image.Cat,
                title = "Oops!",
                subtitle = it,
            )
        },
        onSuccess = { cartItems ->
            LazyColumn(
                modifier = Modifier.fillMaxSize()
                    .padding(all = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = cartItems,
                    key = { it.id }
                ) { cartItem ->
                    CartItemCard(
                        cartItem = cartItem,
                        onClick = { navigateToProductDetails(cartItem.product.id) },
                        onDeleteCart = {
                            viewModel.onCartItemDelete(
                                cartId = it,
                                onError = onError,
                                onSuccess = {
                                    onSuccess("Cart Item Deleted")
                                },
                            )
                        },
                        onCartQuantityChange = {
                            viewModel.onCartItemQuantityChange(
                                cartId = cartItem.id,
                                quantity = it,
                                onError = onError,
                            )
                        },
                    )
                }
            }
        },
    )
}