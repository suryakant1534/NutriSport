package com.nutrisport.shared

import androidx.compose.runtime.Composable

typealias VoidCallback = () -> Unit

typealias VoidCallbackWithParam<T> = (T) -> Unit

typealias ComposableVoidCallback = @Composable () -> Unit

typealias ComposableVoidCallbackWithParam<T> = @Composable (T) -> Unit