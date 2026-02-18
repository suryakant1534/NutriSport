package com.nutrisport.networking

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.darwin.Darwin

internal actual fun engineFactory(): HttpClientEngineFactory<*> {
    return Darwin
}