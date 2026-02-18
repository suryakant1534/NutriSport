package com.nutrisport.shared.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.Surface
import com.nutrisport.shared.component.CategoryCard
import com.nutrisport.shared.domain.ProductCategory

@Preview
@Composable
fun CategoryCardPreview() {
    Box(
        modifier = Modifier
            .height(150.dp)
            .width(500.dp)
            .background(Surface)
            .padding(all = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        CategoryCard(
            category = ProductCategory.PreWorkout,
            onClick = {},
        )
    }
}