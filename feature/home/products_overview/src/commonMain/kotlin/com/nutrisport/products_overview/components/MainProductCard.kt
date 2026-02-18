package com.nutrisport.products_overview.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconWhite
import com.nutrisport.shared.Resources
import com.nutrisport.shared.TextBrand
import com.nutrisport.shared.TextWhite
import com.nutrisport.shared.body
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.title
import com.nutrisport.shared.zero
import org.jetbrains.compose.resources.painterResource

@Composable
fun MainProductCard(
    modifier: Modifier = Modifier,
    product: Product,
    isLarge: Boolean = false,
    onClick: (productId: String) -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition()
    val animateScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        )
    )

    val animateRotation by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        )
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick(product.id) },
    ) {
        AsyncImage(
            model = product.thumbnail,
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize()
                .then(
                    if (isLarge) Modifier
                        .scale(animateScale)
                        .rotate(animateRotation)
                    else Modifier
                ),
            contentDescription = "Product thumbnail",
            contentScale = ContentScale.Crop,
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black,
                            Color.Black.zero,
                        ),
                        startY = Float.POSITIVE_INFINITY,
                        endY = 0.0f,
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
            ) {
                product.Info()

                product.MetaData()
            }
        }
    }
}

@Composable
fun Product.Info(
    modifier: Modifier = Modifier,
) = Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(4.dp),
) {
    Text(
        text = title,
        fontFamily = title(),
        fontSize = FontSize.Medium,
        fontWeight = FontWeight.Medium,
        color = TextWhite,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = FontSize.Medium * 1.2,
    )

    Text(
        text = description,
        fontFamily = body(),
        fontSize = FontSize.Regular,
        fontWeight = FontWeight.Normal,
        color = TextWhite,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        lineHeight = FontSize.Regular * 1.2,
    )
}

@Composable
fun Product.MetaData(
    modifier: Modifier = Modifier
) = Row(
    modifier = modifier,
) {
    AnimatedContent(
        targetState = category,
        modifier = Modifier.weight(1f),
    ) { category ->
        if (ProductCategory.valueOf(category) != ProductCategory.Accessories) Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Resources.Icon.Weight),
                contentDescription = "Weight",
                tint = IconWhite,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${weight}g",
                fontFamily = body(),
                fontWeight = FontWeight.Normal,
                fontSize = FontSize.ExtraSmall,
                color = TextWhite,
                modifier = Modifier.weight(1f),
            )
        }
    }

    Text(
        text = "$$price",
        modifier = Modifier.weight(1f),
        fontFamily = body(),
        fontWeight = FontWeight.Medium,
        fontSize = FontSize.ExtraRegular,
        color = TextBrand,
        textAlign = TextAlign.End,
    )
}