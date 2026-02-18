package com.nutrisport.paypal.impl

import com.nutrisport.paypal.PaypalAuth
import com.nutrisport.shared.Constants
import com.nutrisport.shared.domain.OAuthToken
import com.nutrisport.shared.util.NetworkError
import com.nutrisport.shared.util.Result
import com.nutrisport.shared.util.handleStatusCode
import com.nutrisport.shared.util.onSuccess
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BasicAuthCredentials
import io.ktor.client.plugins.auth.providers.basic
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.path
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException
import nutrisport.paypal.generated.resources.Res
import nutrisport.paypal.generated.resources.paypal_client_id
import nutrisport.paypal.generated.resources.paypal_secret_key
import org.jetbrains.compose.resources.getString

class PaypalAuthImpl(private val ksafe: KSafe) : PaypalAuth {
    private var isInitialize = false
    private lateinit var httpClient: HttpClient

    override suspend fun fetchSession(): Result<OAuthToken, NetworkError> {
        val response = try {
            httpClient.post {
                parameter("grant_type", "client_credentials")
                contentType(ContentType.Application.FormUrlEncoded)
            }
        } catch (_: UnresolvedAddressException) {
            return Result.Error(NetworkError.NO_INTERNET)
        } catch (_: SerializationException) {
            return Result.Error(NetworkError.SERIALIZATION_ERROR)
        }

        return handleStatusCode<OAuthToken>(
            statusCode = response.status.value,
            onSuccess = response::body,
        ).onSuccess { response ->
            ksafe.put(Constants.ACCESS_TOKEN_KEY, response.accessToken)
        }
    }

    override fun initialize(httpClient: HttpClient) {
        if (!isInitialize) preparePaypalClient(httpClient)
        isInitialize = true
    }

    private fun preparePaypalClient(httpClient: HttpClient) {
        this.httpClient = httpClient.config {
            defaultRequest { url { path("v1", "oauth2", "token") } }

            install(Auth) {
                providers.clear()

                basic {
                    credentials {
                        BasicAuthCredentials(
                            username = getString(Res.string.paypal_client_id),
                            password = getString(Res.string.paypal_secret_key),
                        )
                    }

                    sendWithoutRequest { true }
                }

                reAuthorizeOnResponse { false }
            }
        }
    }
}