package com.nutrisport.payment_completed.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.nutrisport.payment_completed.PaymentCompleted
import kotlin.random.Random

@Composable
@Preview(widthDp = 440, heightDp = 956)
fun PaymentCompletedPreview() = PaymentCompleted(
    onBack = {},
    success = Random.nextBoolean(),
    message = null,
)