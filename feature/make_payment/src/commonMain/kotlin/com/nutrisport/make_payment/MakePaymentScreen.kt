package com.nutrisport.make_payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.component.PrimaryButton
import com.nutrisport.shared.display
import com.nutrisport.shared.intent.Intent
import com.nutrisport.shared.title

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MakePaymentScreen(
    payerActionUrl: String,
    intent: Intent,
) {
    LaunchedEffect(payerActionUrl) {
        intent.openWebUrl(payerActionUrl)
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
                        text = "Make Payment",
                        fontFamily = display(),
                        fontWeight = FontWeight.Normal,
                        fontSize = FontSize.Large,
                        color = TextPrimary,
                    )
                },
            )
        },
        containerColor = Surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(
                12.dp,
                alignment = Alignment.CenterVertically
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LoadingCard(isExpanded = false)

            Text(
                text = """
                Make payment on paypal, if paypal does not open automatically.
                You can open paypal or copy url and open on your browser.
            """.trimIndent(),
                fontFamily = title(),
                fontSize = FontSize.Regular,
                fontWeight = FontWeight.Normal,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                val clipboardManager = LocalClipboardManager.current

                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    isSecondary = true,
                    icon = Resources.Icon.Edit,
                    text = "Copy URL",
                    onClick = {
                        clipboardManager.setText(AnnotatedString(payerActionUrl))
                    },
                )

                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    icon = Resources.Image.PaypalLogo,
                    iconColor = Color.Unspecified,
                    text = "Open Paypal",
                    onClick = {
                        intent.openWebUrl(payerActionUrl)
                    }
                )
            }
        }
    }
}