package com.nutrisport.paypal.impl

import com.nutrisport.paypal.PaypalOrderRepository
import com.nutrisport.shared.domain.OrderRequest
import com.nutrisport.shared.domain.OrderResponse
import com.nutrisport.shared.domain.PaypalOrder
import com.nutrisport.shared.util.NetworkError
import com.nutrisport.shared.util.Result
import com.nutrisport.shared.util.handleStatusCode
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.path
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException

class PaypalOrderRepositoryImpl(httpClient: HttpClient) : PaypalOrderRepository {
    private val httpClient = httpClient.config {
        defaultRequest { url { path("v2", "checkout", "orders/") } }
    }

    override suspend fun create(request: OrderRequest): Result<OrderResponse, NetworkError> {
        val response: HttpResponse = try {
            httpClient.post {
                setBody(request)
                contentType(ContentType.Application.Json)
                accept(ContentType.Application.Json)
            }
        } catch (_: SerializationException) {
            return Result.Error(NetworkError.SERIALIZATION_ERROR)
        } catch (_: UnresolvedAddressException) {
            return Result.Error(NetworkError.NO_INTERNET)
        }

        return handleStatusCode(
            statusCode = response.status.value,
            onSuccess = response::body,
        )
    }

    override suspend fun getById(id: String): Result<PaypalOrder, NetworkError> {
        val response: HttpResponse = try {
            httpClient.get(id) {
                accept(ContentType.Application.Json)
            }
        } catch (_: SerializationException) {
            return Result.Error(NetworkError.SERIALIZATION_ERROR)
        } catch (_: UnresolvedAddressException) {
            return Result.Error(NetworkError.NO_INTERNET)
        }

        return handleStatusCode(
            statusCode = response.status.value,
            onSuccess = response::body,
        )
    }
}