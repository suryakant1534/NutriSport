package com.nutrisport.shared.util

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.nutrisport.shared.ComposableVoidCallback
import com.nutrisport.shared.ComposableVoidCallbackWithParam

sealed class RequestState<out R> {
    data object Idle : RequestState<Nothing>()
    data object Loading : RequestState<Nothing>()
    data class Success<out R>(val data: R) : RequestState<R>()
    data class Error(val message: String) : RequestState<Nothing>()

    fun isIdle() = this is Idle
    fun isLoading() = this is Loading
    fun isSuccess() = this is Success
    fun isError() = this is Error

    fun getSuccessData() = (this as Success).data
    fun getSuccessDataOrNull() = if (isSuccess()) getSuccessData() else null
    fun getErrorMessage() = (this as Error).message
    fun getErrorMessageOrNull() = if (isError()) getErrorMessage() else null
}

@Composable
fun <R> RequestState<R>.DisplayResult(
    modifier: Modifier = Modifier,
    onIdle: ComposableVoidCallback? = null,
    onLoading: ComposableVoidCallback? = null,
    onError: ComposableVoidCallbackWithParam<String>? = null,
    onSuccess: ComposableVoidCallbackWithParam<R>,
    transitionSpec: ContentTransform? = scaleIn(tween(durationMillis = 400))
            + fadeIn(tween(durationMillis = 800))
            togetherWith scaleOut(tween(durationMillis = 400))
            + fadeOut(tween(durationMillis = 800)),
    backgroundColor: Color? = null
) {
    AnimatedContent(
        modifier = modifier.background(color = backgroundColor ?: Color.Unspecified),
        targetState = this,
        transitionSpec = {
            transitionSpec ?: (EnterTransition.None togetherWith ExitTransition.None)
        },
        label = "Content Animation",
    ) { state ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            when (state) {
                is RequestState.Idle -> {
                    onIdle?.invoke()
                }

                is RequestState.Loading -> {
                    onLoading?.invoke()
                }

                is RequestState.Success -> {
                    onSuccess(state.data)
                }

                is RequestState.Error -> {
                    onError?.invoke(state.message)
                }
            }
        }
    }
}