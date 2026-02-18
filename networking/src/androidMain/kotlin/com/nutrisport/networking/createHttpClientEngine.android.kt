package com.nutrisport.networking

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp

internal actual fun engineFactory(): HttpClientEngineFactory<*> = OkHttp
