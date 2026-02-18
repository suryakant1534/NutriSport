package com.nutrisport.shared.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.BorderIdle
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.SurfaceLighter
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.display
import com.nutrisport.shared.domain.ProductCategory

@Composable
fun CategoryCard(
    category: ProductCategory,
    modifier: Modifier = Modifier,
    onClick: (ProductCategory) -> Unit,
    shape: Shape = RoundedCornerShape(12.dp),
) = Row(
    modifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(SurfaceLighter)
        .clickable { onClick(category) }
        .border(1.dp, BorderIdle, shape)
        .padding(horizontal = 16.dp, vertical = 20.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
) {
    CategoryDot(color = category.color)

    CategoryTitle(
        category = category.title,
        modifier = Modifier.weight(1f)
    )
}

@Composable
fun CategoryTitle(
    category: String,
    modifier: Modifier = Modifier,
) = Text(
    text = category,
    modifier = modifier,
    fontFamily = display(),
    fontWeight = FontWeight.Normal,
    fontSize = FontSize.ExtraMedium,
    color = TextPrimary,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
)

@Composable
fun CategoryDot(
    color: Color,
    modifier: Modifier = Modifier,
) = Box(
    modifier = modifier
        .size(12.dp)
        .clip(CircleShape)
        .background(color),
)