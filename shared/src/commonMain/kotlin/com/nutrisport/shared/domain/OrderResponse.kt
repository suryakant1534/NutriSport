package com.nutrisport.shared.domain

import kotlinx.serialization.Serializable

@Serializable
data class OrderResponse(
    val id: String,
    val status: Status,
    val links: List<Link>,
)

@Serializable
data class Link(
    val href: String,
    val rel: String,
    val method: Method,
)

@Serializable
enum class Status {
    CREATED,
    SAVED,
    APPROVED,
    VOIDED,
    COMPLETED,
    PAYER_ACTION_REQUIRED
}

@Serializable
enum class Method {
    GET,
    POST,
    PUT,
    DELETE,
    HEAD,
    CONNECT,
    OPTIONS,
    PATCH,
}