package com.nutrisport.shared.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlin.time.Clock

@Serializable
data class OAuthToken(
    val scope: String,
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("token_type")
    val tokenType: String,
    @SerialName("app_id")
    val appId: String,
    @SerialName("expires_in")
    val expiresIn: Int,
    val nonce: String,
    @Transient
    val issuedAt: Long = Clock.System.now().toEpochMilliseconds()
)