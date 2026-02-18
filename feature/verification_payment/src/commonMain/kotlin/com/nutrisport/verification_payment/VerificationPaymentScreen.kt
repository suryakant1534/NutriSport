package com.nutrisport.verification_payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Surface
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.display
import com.nutrisport.shared.title
import com.nutrisport.shared.util.ObserveAsEvents
import com.nutrisport.verification_payment.event.VerificationPaymentEvent

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun VerificationPaymentScreen(
    viewModel: VerificationPaymentViewModel,
    navigateToPaymentCompleted: (
        success: Boolean,
        message: String?,
    ) -> Unit,
) {
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is VerificationPaymentEvent.OnNavigateToPaymentCompletedEvent -> {
                navigateToPaymentCompleted(event.success, event.message)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Surface,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = IconPrimary,
                    scrolledContainerColor = Surface,
                ),
                title = {
                    Text(
                        text = "Verification Payment",
                        fontFamily = display(),
                        fontWeight = FontWeight.Normal,
                        fontSize = FontSize.Large,
                        color = TextPrimary,
                    )
                },
            )
        },
        containerColor = Surface,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(
                12.dp,
                alignment = Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LoadingCard(isExpanded = false)
            Text(
                text = """
                Verifying payment..
                Please wait..
                Do not press back or close the app.
            """.trimIndent(),
                textAlign = TextAlign.Center,
                fontFamily = title(),
                fontSize = FontSize.Regular,
                fontWeight = FontWeight.Normal,
                color = TextPrimary,
            )
        }
    }
}