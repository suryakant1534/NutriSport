package com.nutrisport.shared.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.IconSecondary

@Composable
fun LoadingCard(
    modifier: Modifier = Modifier,
    isExpanded: Boolean = true,
) {
    Box(
        modifier = modifier
            .then(
                if (isExpanded) Modifier.fillMaxSize()
                else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = IconSecondary,
            strokeWidth = 2.dp,
            modifier = Modifier.size(24.dp),
        )
    }
}