package id.santap.core.domain.model

sealed class Resource<out T> {
    data class Loading<out T>(val data: T? = null) : Resource<T>()
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error<out T>(val type: ErrorType, val data: T? = null) : Resource<T>()
}
