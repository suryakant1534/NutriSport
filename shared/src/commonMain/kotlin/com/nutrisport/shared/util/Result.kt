package com.nutrisport.shared.util

import com.nutrisport.shared.util.Error as UtilError

typealias EmptyResult<E> = Result<Unit, E>

sealed interface Result<out Data, out Error : UtilError> {
    data class Success<out Data>(val data: Data) : Result<Data, Nothing>
    data class Error<out Error : UtilError>(val error: Error) : Result<Nothing, Error>
}

inline fun <T, E : UtilError, R> Result<T, E>.map(map: (T) -> R): Result<R, E> {
    return when (this) {
        is Result.Error -> Result.Error(error)
        is Result.Success -> Result.Success(map(data))
    }
}

fun <T, E : UtilError> Result<T, E>.asEmptyDataResult(): EmptyResult<E> {
    return map { }
}

inline fun <T, E : UtilError> Result<T, E>.onSuccess(action: (T) -> Unit): Result<T, E> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <T, E : UtilError> Result<T, E>.onError(action: (E) -> Unit): Result<T, E> {
    if (this is Result.Error) action(error)
    return this
}