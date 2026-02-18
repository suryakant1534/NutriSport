package com.nutrisport.shared.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.Surface
import com.nutrisport.shared.component.ProductCard
import com.nutrisport.shared.domain.Product

@Preview
@Composable
fun ProductCardPreview() {
    Box(
        modifier = Modifier
            .background(color = Surface)
            .padding(20.dp),
    ) {
        ProductCard(
            product = Product(
                id = "1",
                title = "Product 1",
                description = "Description of product card 1",
                thumbnail = "https://www.bigfootdigital.co.uk/wp-content/uploads/2020/07/image-optimisation-scaled.jpg",
                category = "Accessories",
                price = 10.0,
                popular = false,
                new = false,
                discounted = false,
            ),
            onClick = {
                println("Product card was clicked!")
            }
        )
    }
}