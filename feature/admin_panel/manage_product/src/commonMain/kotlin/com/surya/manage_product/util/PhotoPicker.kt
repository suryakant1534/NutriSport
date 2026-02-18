package com.surya.manage_product.util

import androidx.compose.runtime.Composable

interface PhotoPicker {
    @Composable
    fun Initialize(
        onImageSelect: (uri: String?) -> Unit
    )

    fun launch()
}