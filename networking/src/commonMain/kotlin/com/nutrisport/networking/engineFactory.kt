package com.nutrisport.networking

import io.ktor.client.engine.HttpClientEngineFactory

internal expect fun engineFactory(): HttpClientEngineFactory<*>