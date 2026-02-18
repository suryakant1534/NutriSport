package com.nutrisport.shared.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.body
import com.nutrisport.shared.helper.CartItemWrapper
import com.nutrisport.shared.title
import org.jetbrains.compose.resources.painterResource

@Composable
fun CartItemCard(
    cartItem: CartItemWrapper,
    modifier: Modifier = Modifier,
    onCartQuantityChange: (quantity: Int) -> Unit,
    onDeleteCart: (cartId: String) -> Unit,
    onClick: (productId: String) -> Unit,
    shape: Shape = RoundedCornerShape(12.dp),
) = Row(
    modifier = modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Max)
        .clip(shape)
        .background(SurfaceLighter)
        .clickable { onClick(cartItem.product.id) }
        .border(1.dp, BorderIdle, shape),
    verticalAlignment = Alignment.CenterVertically,
) {
    ProductThumbnail(
        cartItem.product.thumbnail,
        shape = shape,
    )

    CartItemInfo(
        modifier = modifier.weight(1f),
        cartItem = cartItem,
        onCartQuantityChange = onCartQuantityChange,
        onDeleteCart = onDeleteCart,
    )
}

@Composable
fun CartItemInfo(
    cartItem: CartItemWrapper,
    modifier: Modifier = Modifier,
    onCartQuantityChange: (quantity: Int) -> Unit,
    onDeleteCart: (cartId: String) -> Unit,
) = Column(
    modifier = modifier.fillMaxWidth()
        .padding(all = 12.dp),
    verticalArrangement = Arrangement.spacedBy(
        space = if (cartItem.flavor == null) 24.dp else 8.dp,
        alignment = Alignment.CenterVertically,
    )
) {
    cartItem.Info(onDeleteCart = onDeleteCart)

    cartItem.MetaData(
        onCartQuantityChange = onCartQuantityChange,
        onDeleteCart = onDeleteCart,
    )
}

@Composable
private fun CartItemWrapper.Info(
    modifier: Modifier = Modifier,
    onDeleteCart: (cartId: String) -> Unit,
) = Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(4.dp)
) {
    ProductTitle(product.title) { onDeleteCart(id) }

    flavor?.let { CartItemFlavor(it) }
}

@Composable
private fun ProductTitle(
    title: String,
    modifier: Modifier = Modifier,
    onDeleteClick: () -> Unit,
) = Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(
        text = title,
        modifier = Modifier.weight(1f),
        fontFamily = title(),
        fontSize = FontSize.Medium,
        fontWeight = FontWeight.Medium,
        color = TextPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )

    Box(
        modifier = Modifier
            .height(30.dp)
            .width(30.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Surface)
            .clickable(onClick = onDeleteClick)
            .border(1.dp, BorderIdle, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Resources.Icon.Delete),
            contentDescription = "Delete Cart Item",
            modifier = Modifier.size(14.dp),
            tint = IconPrimary,
        )
    }
}

@Composable
private fun CartItemFlavor(
    flavor: String,
    modifier: Modifier = Modifier,
) = Text(
    text = "Flavor: $flavor",
    modifier = modifier,
    fontFamily = body(),
    fontSize = FontSize.ExtraSmall,
    fontWeight = FontWeight.Normal,
    color = TextPrimary,
)

@Composable
private fun CartItemWrapper.MetaData(
    onCartQuantityChange: (quantity: Int) -> Unit,
    onDeleteCart: (cartId: String) -> Unit,
    modifier: Modifier = Modifier,
) = Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(
        text = "$ ${product.price}",
        fontFamily = body(),
        fontSize = FontSize.ExtraRegular,
        fontWeight = FontWeight.Medium,
        color = TextSecondary,
    )

    QuantityCounter(
        quantity = quantity,
        size = QuantityCounterSize.Small,
        maxQuantity = 10,
        onChange = onCartQuantityChange,
        onDelete = { onDeleteCart(id) },
    )
}

@Composable
private fun ProductThumbnail(
    thumbnail: String,
    modifier: Modifier = Modifier,
    shape: Shape
) = AsyncImage(
    model = thumbnail,
    modifier = modifier
        .width(120.dp)
        .fillMaxHeight()
        .clip(shape)
        .background(SurfaceLighter)
        .border(1.dp, BorderIdle, shape),
    contentDescription = "Product Thumbnail",
    contentScale = ContentScale.Crop,
)