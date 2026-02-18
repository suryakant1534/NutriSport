package com.nutrisport.paypal

import com.nutrisport.shared.domain.OAuthToken
import com.nutrisport.shared.util.NetworkError
import com.nutrisport.shared.util.Result
import io.ktor.client.HttpClient

interface PaypalAuth {
    fun initialize(httpClient: HttpClient)
    suspend fun fetchSession(): Result<OAuthToken, NetworkError>
}