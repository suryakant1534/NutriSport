package com.nutrisport.profile

import ContentWithMessageBar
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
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
import rememberMessageBarState

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ProfileScreen(
    viewModel: ProfileViewModel,
    navigateToBack: () -> Unit,
) {
    Scaffold(
        containerColor = Surface,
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
                        text = "My Profile",
                        fontFamily = display(),
                        fontSize = FontSize.Large,
                        color = TextPrimary,
                    )
                }
            )
        },
        contentColor = Surface,
    ) { innerPadding ->
        viewModel.screenState.DisplayResult(
            modifier = Modifier.padding(innerPadding),
            onLoading = ::LoadingCard,
            onSuccess = {
                val messageBarState = rememberMessageBarState()

                ContentWithMessageBar(
                    modifier = Modifier.fillMaxSize(),
                    errorMaxLines = 2,
                    contentBackgroundColor = Surface,
                    messageBarState = messageBarState,
                    successContentColor = TextPrimary,
                    successContainerColor = SurfaceBrand,
                    errorContentColor = TextWhite,
                    errorContainerColor = SurfaceError,
                ) {
                    val focusRequester = remember { FocusRequester() }
                    val focusManager = LocalFocusManager.current

                    Column(
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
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

                        PrimaryButton(
                            enabled = if (viewModel.isUpdating) false else viewModel.isFormValid,
                            text = if (viewModel.isUpdating) "Updating..." else "Update",
                            icon = Resources.Icon.Checkmark,
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.updateProfile(
                                    onSuccess = {
                                        messageBarState.addSuccess("Profile updated successfully!")
                                    },
                                    onError = messageBarState::addError
                                )
                            },
                        )
                    }
                }
            },
            onError = { errorMessage ->
                InfoCard(
                    image = Resources.Image.Cat,
                    title = "Oops!",
                    subtitle = errorMessage,
                )
            },
        )
    }
}