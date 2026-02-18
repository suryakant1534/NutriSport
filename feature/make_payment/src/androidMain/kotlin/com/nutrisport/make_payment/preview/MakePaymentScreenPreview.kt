package com.nutrisport.make_payment.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nutrisport.make_payment.MakePaymentScreen
import com.nutrisport.shared.intent.Intent

@Preview
@Composable
fun MakePaymentScreenPreview() = Box(
    modifier = Modifier
        .height(956.dp)
        .width(440.dp),
) {
    MakePaymentScreen(
        payerActionUrl = "http://google.com",
        intent = object : Intent {
            override fun openWebUrl(url: String, onNoBrowserFound: (() -> Unit)?) {}
        }
    )
}