package com.nutrisport.networking

import com.nutrisport.paypal.PaypalAuth
import com.nutrisport.shared.Constants
import com.nutrisport.shared.Constants.PAYPAL_BASE_URL
import com.nutrisport.shared.util.map
import com.nutrisport.shared.util.onSuccess
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.EMPTY
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createHttpClient(
    ksafe: KSafe,
    paypalAuth: PaypalAuth,
) = HttpClient(engineFactory()) {
    install(DefaultRequest) {
        url {
            protocol = URLProtocol.HTTPS
            host = PAYPAL_BASE_URL
        }
    }

    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            }
        )
    }

    install(Logging) {
        level = LogLevel.INFO
        logger = Logger.EMPTY
    }

    install(Auth) {
        bearer {
            loadTokens {
                ksafe.get<String?>(Constants.ACCESS_TOKEN_KEY, null)?.let { accessToken ->
                    BearerTokens(accessToken, null)
                }
            }

            refreshTokens {
                paypalAuth.initialize(client)
                paypalAuth.fetchSession().map { it.accessToken }.onSuccess { accessToken ->
                    return@refreshTokens BearerTokens(accessToken, null)
                }
                null
            }

            sendWithoutRequest { true }
        }
    }
}