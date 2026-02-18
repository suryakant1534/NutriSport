package com.nutrisport.shared.util

suspend inline fun <Data> handleStatusCode(
    statusCode: Int,
    onSuccess: suspend () -> Data,
): Result<Data, NetworkError> = when (statusCode) {
    in 200..299 -> Result.Success(onSuccess())
    401 -> Result.Error(NetworkError.UNAUTHORIZED)
    408 -> Result.Error(NetworkError.REQUEST_TIMEOUT)
    409 -> Result.Error(NetworkError.CONFLICT)
    413 -> Result.Error(NetworkError.PAYLOAD_TOO_LARGE)
    429 -> Result.Error(NetworkError.TOO_MANY_REQUESTS)
    502 -> Result.Error(NetworkError.BAD_GATEWAY)
    503 -> Result.Error(NetworkError.SERVICE_UNAVAILABLE)
    in 500 until 600 -> Result.Error(NetworkError.INTERNAL_SERVER_ERROR)
    else -> Result.Error(NetworkError.UNKNOWN)
}