package com.nutrisport.shared.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.body
import com.nutrisport.shared.domain.Product
import com.nutrisport.shared.domain.ProductCategory
import com.nutrisport.shared.half
import com.nutrisport.shared.title
import org.jetbrains.compose.resources.painterResource

@Composable
fun ProductCard(
    modifier: Modifier = Modifier,
    product: Product,
    onClick: (productId: String) -> Unit,
    shape: Shape = RoundedCornerShape(size = 12.dp),
) = Box(
    modifier = modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
        .clip(shape)
        .border(width = 1.dp, color = BorderIdle, shape)
        .background(SurfaceLighter)
        .clickable(onClick = { onClick(product.id) }),
) {
    Row {
        AsyncImage(
            model = product.thumbnail,
            contentDescription = "Product Thumbnail",
            modifier = Modifier
                .fillMaxHeight()
                .width(120.dp)
                .clip(shape)
                .border(width = 1.dp, color = BorderIdle, shape),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(all = 12.dp),
        ) {
            product.Info()
            Spacer(
                modifier = Modifier.heightIn(min = 8.dp)
                    .weight(1f),
            )
            product.MetaData()
        }
    }
}

@Composable
private fun Product.Info(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            maxLines = 2,
            fontFamily = title(),
            fontSize = FontSize.Medium,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            overflow = TextOverflow.Ellipsis,
            lineHeight = FontSize.Medium * 1.3,
        )

        Text(
            text = description,
            maxLines = 3,
            fontFamily = body(),
            fontWeight = FontWeight.Normal,
            fontSize = FontSize.Regular,
            color = TextPrimary.half,
            overflow = TextOverflow.Ellipsis,
            lineHeight = FontSize.Regular * 1.3,
        )
    }
}

@Composable
private fun Product.MetaData(
    modifier: Modifier = Modifier,
) {
    Row(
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
                    tint = IconPrimary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${weight}g",
                    fontFamily = body(),
                    fontWeight = FontWeight.Normal,
                    fontSize = FontSize.ExtraSmall,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Text(
            text = "$ $price",
            modifier = Modifier.weight(1f),
            fontFamily = body(),
            fontWeight = FontWeight.Medium,
            fontSize = FontSize.ExtraRegular,
            color = TextSecondary,
            textAlign = TextAlign.End,
        )
    }
}
