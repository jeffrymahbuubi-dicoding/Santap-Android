package id.santap.core.data.source.remote.network

import id.santap.core.domain.model.ErrorType

sealed class ApiResponse<out T> {
    data class Success<out T>(val data: T) : ApiResponse<T>()
    data object Empty : ApiResponse<Nothing>()
    data class Error(val type: ErrorType) : ApiResponse<Nothing>()
}
