package com.nutrisport.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.component.CategoryCard
import com.nutrisport.shared.domain.ProductCategory

@Composable
fun CategoriesScreen(
    navigateToCategory: (category: ProductCategory) -> Unit,
) = Column(
    modifier = Modifier
        .fillMaxSize()
        .padding(all = 12.dp)
        .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    ProductCategory.entries.forEach { category ->
        CategoryCard(
            category = category,
            onClick = navigateToCategory,
        )
    }
}