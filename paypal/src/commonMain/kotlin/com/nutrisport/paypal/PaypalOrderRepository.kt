package com.nutrisport.paypal

import com.nutrisport.shared.domain.OrderRequest
import com.nutrisport.shared.domain.OrderResponse
import com.nutrisport.shared.domain.PaypalOrder
import com.nutrisport.shared.util.NetworkError
import com.nutrisport.shared.util.Result

interface PaypalOrderRepository {
    suspend fun create(request: OrderRequest): Result<OrderResponse, NetworkError>

    suspend fun getById(id: String): Result<PaypalOrder, NetworkError>
}