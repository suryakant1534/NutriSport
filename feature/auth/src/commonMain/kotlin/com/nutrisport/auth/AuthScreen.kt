package com.nutrisport.auth

import ContentWithMessageBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nutrisport.auth.component.GoogleButton
import com.nutrisport.shared.Alpha
import com.nutrisport.shared.FontSize
import com.nutrisport.shared.Surface
import com.nutrisport.shared.SurfaceBrand
import com.nutrisport.shared.SurfaceError
import com.nutrisport.shared.TextPrimary
import com.nutrisport.shared.TextSecondary
import com.nutrisport.shared.TextWhite
import com.nutrisport.shared.body
import com.nutrisport.shared.display
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import rememberMessageBarState

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    navigateToHome: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val messageBarState = rememberMessageBarState()
    var loadingState by remember { mutableStateOf(false) }

    Scaffold { padding ->
        ContentWithMessageBar(
            errorMaxLines = 2,
            contentBackgroundColor = Surface,
            messageBarState = messageBarState,
            successContentColor = TextPrimary,
            successContainerColor = SurfaceBrand,
            errorContentColor = TextWhite,
            errorContainerColor = SurfaceError,
            modifier = Modifier.padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(all = 24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                ) {
                    Text(
                        text = "NUTRISPORT",
                        textAlign = TextAlign.Center,
                        fontFamily = display(),
                        fontSize = FontSize.ExtraLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.Normal,
                    )

                    Text(
                        text = "Sing in to Continue",
                        modifier = Modifier.alpha(Alpha.HALF),
                        textAlign = TextAlign.Center,
                        fontFamily = body(),
                        fontSize = FontSize.ExtraRegular,
                        color = TextPrimary,
                        fontWeight = FontWeight.Normal,
                    )
                }

                var enabled by remember { mutableStateOf(true) }

                GoogleButton(
                    loading = loadingState,
                    enabled = enabled,
                    onClick = {
                        loadingState = true
                        viewModel.signIn(
                            onSuccess = { user ->
                                viewModel.createCustomer(
                                    user = user,
                                    onSuccess = {
                                        enabled = false
                                        loadingState = false
                                        messageBarState.addSuccess("Authentication successfully!")
                                        scope.launch(Dispatchers.Main) {
                                            delay(3000)
                                            navigateToHome()
                                        }
                                    },
                                    onError = { error ->
                                        loadingState = false
                                        messageBarState.addError(error)
                                    }
                                )
                            },
                            onFailure = {
                                loadingState = false
                                messageBarState.addError(it.message ?: "Unknown Error..")
                            }
                        )
                    }
                )
            }
        }
    }
}