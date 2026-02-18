package com.nutrisport.payment_completed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.component.InfoCard
import com.nutrisport.shared.component.PrimaryButton

@Composable
fun PaymentCompleted(
    success: Boolean,
    message: String?,
    onBack: () -> Unit,
) = Scaffold(
    containerColor = Surface,
) { innerPadding ->
    Column(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .padding(all = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            InfoCard(
                image = Resources.Image.run { if (success) Checkmark else Cat },
                title = if (success) "Success!" else "Oops!",
                subtitle = message ?: if (success) "Payment completed successfully."
                else "Something went wrong.",
            )
        }

        PrimaryButton(
            icon = Resources.Icon.RightArrow,
            text = "Go Back",
            onClick = onBack,
        )
    }
}