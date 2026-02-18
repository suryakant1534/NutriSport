package com.nutrisport.checkout

import ContentWithMessageBar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.IconPrimary
import com.nutrisport.shared.Resources
import com.nutrisport.shared.Surface
import com.nutrisport.shared.SurfaceBrand
import com.nutrisport.shared.SurfaceError
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextWhite
import com.nutrisport.shared.component.InfoCard
import com.nutrisport.shared.component.LoadingCard
import com.nutrisport.shared.component.PrimaryButton
import com.nutrisport.shared.component.ProfileForm
import com.nutrisport.shared.display
import com.nutrisport.shared.util.DisplayResult
import org.jetbrains.compose.resources.painterResource

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CheckoutScreen(
    viewModel: CheckoutViewModel,
    navigateToBack: () -> Unit,
    navigateToPaymentCompleted: (
        success: Boolean,
        message: String?,
    ) -> Unit,
    navigateToMakePayment: (payerActionUrl: String) -> Unit,
) {
    val screenState by viewModel.screenState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Surface,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = IconPrimary,
                    scrolledContainerColor = Surface,
                ),
                navigationIcon = {
                    IconButton(onClick = navigateToBack) {
                        Icon(
                            painter = painterResource(Resources.Icon.BackArrow),
                            contentDescription = "Back Arrow",
                            tint = IconPrimary,
                        )
                    }
                },
                title = {
                    Text(
                        text = "Checkout",
                        fontFamily = display(),
                        fontSize = FontSize.Large,
                        color = TextPrimary,
                    )
                },
                actions = {
                    AnimatedVisibility(
                        visible = screenState.isSuccess(),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text(
                            text = "$${viewModel.checkoutAmount}",
                            fontFamily = display(),
                            fontSize = FontSize.ExtraMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            )
        },
        containerColor = Surface,
    ) { innerPadding ->
        ContentWithMessageBar(
            messageBarState = viewModel.messageBarState,
            modifier = Modifier.padding(innerPadding),
            errorMaxLines = 2,
            contentBackgroundColor = Surface,
            successContentColor = TextPrimary,
            successContainerColor = SurfaceBrand,
            errorContentColor = TextWhite,
            errorContainerColor = SurfaceError,
        ) {
            screenState.DisplayResult(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                onLoading = ::LoadingCard,
                onError = { errorMessage ->
                    InfoCard(
                        image = Resources.Image.Cat,
                        title = "Oops!",
                        subtitle = errorMessage,
                    )
                },
                onSuccess = {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        ProfileForm(
                            firstNameField = viewModel.firstNameField,
                            lastNameField = viewModel.lastNameField,
                            emailField = viewModel.emailField,
                            cityField = viewModel.cityField,
                            postalCodeField = viewModel.postalCodeField,
                            addressField = viewModel.addressField,
                            phoneNumberField = viewModel.phoneNumberField,
                            selectedCountry = viewModel.country,
                            onCountrySelected = viewModel::onCountrySelected,
                        )

                        Action(
                            enabled = if (viewModel.isWorking) false else viewModel.isFormValid,
                            onPaypalClick = {
                                viewModel.onPaypalClick(navigateToMakePayment)
                            },
                            onPayOnDeliveryClick = {
                                viewModel.onPayOnDeliveryClick(navigateToPaymentCompleted)
                            },
                        )
                    }
                },
                transitionSpec = fadeIn() togetherWith fadeOut()
            )
        }
    }
}

@Composable
fun Action(
    modifier: Modifier = Modifier,
    onPaypalClick: () -> Unit,
    onPayOnDeliveryClick: () -> Unit,
    enabled: Boolean = true,
) = Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    PrimaryButton(
        enabled = enabled,
        icon = Resources.Image.PaypalLogo,
        text = "Pay with Paypal",
        onClick = onPaypalClick,
        iconColor = Color.Unspecified,
    )

    PrimaryButton(
        enabled = enabled,
        isSecondary = true,
        icon = Resources.Image.ShoppingCart,
        text = "Pay on Delivery",
        onClick = onPayOnDeliveryClick,
    )
}