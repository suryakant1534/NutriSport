package com.nutrisport.product_details

import ContentWithMessageBar
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.BorderSecondary
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.SurfaceBrand
import com.nutrisport.shared.SurfaceError
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.TextWhite
import com.nutrisport.shared.body
import com.nutrisport.shared.component.InfoCard
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.component.PrimaryButton
import com.nutrisport.shared.component.QuantityCounter
import com.nutrisport.shared.component.QuantityCounterSize
import com.nutrisport.shared.display
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.isAccessories
import com.nutrisport.shared.half
import com.nutrisport.shared.title
import com.nutrisport.shared.util.DisplayResult
import org.jetbrains.compose.resources.painterResource
import rememberMessageBarState

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ProductDetailsScreen(
    viewModel: ProductDetailsViewModel,
    navigateToBack: () -> Unit,
    goToCart: () -> Unit,
) {
    val productState by viewModel.productFlow.collectAsStateWithLifecycle()
    val cartQuantity by viewModel.quantityFlow.collectAsStateWithLifecycle()

    productState.DisplayResult(
        modifier = Modifier.fillMaxSize(),
        onLoading = ::LoadingCard,
        onError = { errorMessage ->
            InfoCard(
                image = Resources.Image.Cat,
                title = "Oops!",
                subtitle = errorMessage,
            )
        },
        onSuccess = { product ->
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Surface,
                            titleContentColor = TextPrimary,
                            navigationIconContentColor = IconPrimary,
                            scrolledContainerColor = Surface,
                        ),
                        navigationIcon = {
                            IconButton(onClick = navigateToBack) {
                                Icon(
                                    painter = painterResource(Resources.Icon.BackArrow),
                                    contentDescription = "Back Arrow",
                                    tint = IconPrimary,
                                )
                            }
                        },
                        title = {
                            Text(
                                text = "Product Details",
                                fontFamily = display(),
                                fontSize = FontSize.Large,
                                color = TextPrimary,
                            )
                        },
                        actions = {
                            AnimatedVisibility(
                                visible = cartQuantity > 0
                            ) {
                                QuantityCounter(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    quantity = cartQuantity,
                                    maxQuantity = 10,
                                    size = QuantityCounterSize.Large,
                                    onChange = viewModel::onQuantityChange,
                                    onDelete = viewModel::onDeleteCart,
                                )
                            }
                        }
                    )
                },
                containerColor = Surface,
            ) { innerPadding ->
                val messageBarState = rememberMessageBarState()

                ContentWithMessageBar(
                    errorMaxLines = 2,
                    contentBackgroundColor = Surface,
                    messageBarState = messageBarState,
                    successContentColor = TextPrimary,
                    successContainerColor = SurfaceBrand,
                    errorContentColor = TextWhite,
                    errorContainerColor = SurfaceError,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        product.Info(
                            modifier = Modifier.weight(1f)
                        )

                        product.Action(
                            isCartAdded = cartQuantity > 0,
                            onGoToCart = goToCart,
                            onFlavorChange = viewModel::onFlavorChange,
                            onAddToCart = {
                                viewModel.addToCart(
                                    onError = messageBarState::addError,
                                    onSuccess = messageBarState::addSuccess,
                                )
                            },
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun Product.Info(
    modifier: Modifier = Modifier,
) = Column(
    modifier = modifier.padding(vertical = 12.dp, horizontal = 24.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
) {
    ProductThumbnail(thumbnail = thumbnail)

    MetaData()

    Text(
        text = title,
        color = TextPrimary,
        fontFamily = title(),
        fontWeight = FontWeight.Medium,
        fontSize = FontSize.ExtraMedium,
        lineHeight = FontSize.ExtraMedium * 1.2,
    )

    Text(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
        text = description,
        color = TextPrimary.half,
        fontFamily = body(),
        fontWeight = FontWeight.Normal,
        fontSize = FontSize.Regular,
        lineHeight = FontSize.Regular * 1.2,
    )
}

@Composable
private fun Product.MetaData(
    modifier: Modifier = Modifier,
) = Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
) {
    AnimatedVisibility(
        modifier = Modifier.weight(1f),
        visible = !isAccessories(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                modifier = Modifier.size(14.dp),
                painter = painterResource(Resources.Icon.Weight),
                contentDescription = "Weight Icon",
                tint = IconPrimary,
            )

            Text(
                text = "${weight}g",
                color = TextPrimary,
                fontSize = FontSize.Regular,
                fontFamily = body(),
                fontWeight = FontWeight.Normal,
            )
        }
    }

    Text(
        modifier = Modifier.weight(1f),
        text = "$ $price",
        color = TextSecondary,
        fontSize = FontSize.Medium,
        fontFamily = body(),
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.End,
    )
}

@Composable
private fun ProductThumbnail(
    modifier: Modifier = Modifier,
    thumbnail: String,
) = Box(
    modifier = modifier
        .fillMaxWidth()
        .height(300.dp)
        .background(Surface)
        .clip(RoundedCornerShape(12.dp))
        .border(
            width = 2.dp,
            color = BorderIdle,
            shape = RoundedCornerShape(12.dp)
        ),
    contentAlignment = Alignment.Center,
) {
    AsyncImage(
        modifier = Modifier.fillMaxSize(),
        model = thumbnail,
        contentDescription = "Product Thumbnail",
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun Product.Action(
    modifier: Modifier = Modifier,
    isCartAdded: Boolean,
    onGoToCart: () -> Unit,
    onAddToCart: () -> Unit,
    onFlavorChange: (flavor: String?) -> Unit,
) = AnimatedContent(
    modifier = modifier
        .then(if (flavors.isNullOrEmpty()) Modifier.padding(all = 24.dp) else Modifier),
    targetState = flavors,
) { flavors ->
    if (flavors.isNullOrEmpty()) return@AnimatedContent AddCartButton(
        onAddToCart = onAddToCart,
        isCartAdded = isCartAdded,
        onGoToCart = onGoToCart,
    )
    ActionWithFlavors(
        flavors = flavors,
        isCartAdded = isCartAdded,
        onAddToCart = onAddToCart,
        onGoToCart = onGoToCart,
        onFlavorChange = onFlavorChange,
    )
}

@Composable
private fun ActionWithFlavors(
    modifier: Modifier = Modifier,
    isCartAdded: Boolean,
    flavors: List<String>,
    onAddToCart: () -> Unit,
    onGoToCart: () -> Unit,
    onFlavorChange: (flavor: String?) -> Unit,
) = Column(
    modifier = modifier
        .fillMaxWidth()
        .heightIn(max = 215.dp)
        .background(SurfaceLighter)
        .padding(all = 24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    var selectedFlavor by remember { mutableStateOf<String?>(null) }

    FlavorsWrapper(
        modifier = Modifier.weight(1f),
        flavors = flavors,
        onFlavorSelected = { newFlavor ->
            selectedFlavor = newFlavor
            onFlavorChange(newFlavor)
        }
    )

    AddCartButton(
        enabled = selectedFlavor != null,
        isCartAdded = isCartAdded,
        onAddToCart = onAddToCart,
        onGoToCart = onGoToCart,
    )
}

@Composable
private fun AddCartButton(
    modifier: Modifier = Modifier,
    isCartAdded: Boolean,
    enabled: Boolean = true,
    onAddToCart: () -> Unit,
    onGoToCart: () -> Unit,
) = PrimaryButton(
    modifier = modifier,
    icon = if (isCartAdded) Resources.Icon.RightArrow else Resources.Image.ShoppingCart,
    text = if (isCartAdded) "Go to Cart" else "Add to Cart",
    onClick = if (isCartAdded) onGoToCart else onAddToCart,
    enabled = enabled,
)


@Composable
private fun FlavorsWrapper(
    modifier: Modifier = Modifier,
    flavors: List<String>,
    onFlavorSelected: (flavor: String?) -> Unit,
) {
    var selectedFlavor by remember { mutableStateOf<String?>(null) }

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        flavors.forEach { flavors ->
            FlavorChip(
                flavor = flavors,
                selected = selectedFlavor == flavors,
                onClick = { newFlavor ->
                    selectedFlavor = if (newFlavor == selectedFlavor) null else newFlavor
                    onFlavorSelected(selectedFlavor)
                },
            )
        }
    }
}

@Composable
private fun FlavorChip(
    modifier: Modifier = Modifier,
    flavor: String,
    selected: Boolean = false,
    onClick: (flavor: String) -> Unit,
) {
    val animatedBorderColor by animateColorAsState(
        targetValue = if (selected) BorderSecondary else BorderIdle
    )
    val animatedTextColor by animateColorAsState(
        targetValue = if (selected) TextSecondary else TextPrimary
    )

    Box(
        modifier = modifier
            .widthIn(max = 150.dp)
            .background(Surface)
            .clickable { onClick(flavor) }
            .border(
                width = 1.dp,
                color = animatedBorderColor,
                shape = RoundedCornerShape(6.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            modifier = Modifier.padding(all = 16.dp),
            text = flavor,
            color = animatedTextColor,
            fontSize = FontSize.Small,
            fontFamily = body(),
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
