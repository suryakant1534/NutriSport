package com.nutrisport.products_overview

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrisport.products_overview.components.MainProductCard
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.Resources
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.body
import com.nutrisport.shared.component.InfoCard
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.component.ProductCard
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.half
import com.nutrisport.shared.util.DisplayResult
import kotlin.math.abs

@Composable
fun ProductsOverviewScreen(
    viewModel: ProductsOverviewViewModel,
    navigateToDetails: (productId: String) -> Unit,
) {
    val productsState by viewModel.products.collectAsStateWithLifecycle()
    productsState.DisplayResult(
        modifier = Modifier.fillMaxSize(),
        onLoading = ::LoadingCard,
        onError = { errorMessage ->
            InfoCard(
                image = Resources.Image.Cat,
                title = "Oops!",
                subtitle = errorMessage,
            )
        },
        onSuccess = { products ->
            AnimatedContent(
                targetState = products.isEmpty(),
            ) { isEmpty ->
                if (isEmpty) return@AnimatedContent InfoCard(
                    image = Resources.Image.Cat,
                    title = "Nothing here",
                    subtitle = "No products found",
                )

                Column(
                    modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    NewProductsView(
                        newProducts = products.filter { it.new },
                        modifier = Modifier.weight(1f),
                        navigateToDetails = navigateToDetails,
                    )

                    DiscountedProductsView(
                        discountedProducts = products.filter { it.discounted },
                        modifier = Modifier.weight(1.5f),
                        navigateToDetails = navigateToDetails,
                    )
                }
            }
        }
    )
}

@Composable
private fun NewProductsView(
    newProducts: List<Product>,
    modifier: Modifier = Modifier,
    navigateToDetails: (productId: String) -> Unit,
) {
    val listState = rememberLazyListState()

    val visibleCenterIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { item ->
                val itemCenter = (item.offset + item.size / 2)
                abs(itemCenter - viewportCenter)
            }?.index
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(
            items = newProducts.take(6),
            key = { _, product -> product.id }
        ) { index, product ->
            val isLarge = index == visibleCenterIndex
            val animateScale by animateFloatAsState(
                targetValue = if (isLarge) 1f else .8f,
                animationSpec = tween(300)
            )

            MainProductCard(
                modifier = Modifier
                    .scale(animateScale)
                    .height(300.dp)
                    .fillParentMaxWidth(.5f),
                product = product,
                isLarge = isLarge,
                onClick = navigateToDetails,
            )
        }
    }
}

@Composable
private fun DiscountedProductsView(
    discountedProducts: List<Product>,
    modifier: Modifier = Modifier,
    navigateToDetails: (productId: String) -> Unit,
) = Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    Text(
        text = "Discounted Supplements",
        fontFamily = body(),
        fontSize = FontSize.ExtraRegular,
        color = TextPrimary.half,
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        items(
            items = discountedProducts.take(3),
            key = { product -> product.id }
        ) { product ->
            ProductCard(
                product = product,
                onClick = navigateToDetails,
            )
        }
    }
}