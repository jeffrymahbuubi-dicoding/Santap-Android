package id.santap.core.data.source.remote

import com.google.gson.JsonParseException
import id.santap.core.data.source.remote.network.ApiResponse
import id.santap.core.data.source.remote.network.ApiService
import id.santap.core.data.source.remote.response.RestaurantDetailBody
import id.santap.core.data.source.remote.response.RestaurantResponse
import id.santap.core.domain.model.ErrorType
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.HttpException

class RemoteDataSource(private val apiService: ApiService, private val ioDispatcher: CoroutineDispatcher) {

    fun getRestaurants(): Flow<ApiResponse<List<RestaurantResponse>>> = call {
        val response = apiService.getRestaurants()
        val restaurants = response.restaurants.orEmpty()
        when {
            response.error == true -> ApiResponse.Error(ErrorType.SERVER)
            restaurants.isEmpty() -> ApiResponse.Empty
            else -> ApiResponse.Success(restaurants)
        }
    }

    fun searchRestaurants(query: String): Flow<ApiResponse<List<RestaurantResponse>>> = call {
        val response = apiService.searchRestaurants(query)
        val restaurants = response.restaurants.orEmpty()
        when {
            response.error == true -> ApiResponse.Error(ErrorType.SERVER)
            restaurants.isEmpty() -> ApiResponse.Empty
            else -> ApiResponse.Success(restaurants)
        }
    }

    fun getRestaurantDetail(id: String): Flow<ApiResponse<RestaurantDetailBody>> = call {
        val response = apiService.getRestaurantDetail(id)
        val restaurant = response.restaurant
        when {
            response.error == true -> ApiResponse.Error(ErrorType.SERVER)
            restaurant == null -> ApiResponse.Empty
            else -> ApiResponse.Success(restaurant)
        }
    }

    private fun <T> call(request: suspend () -> ApiResponse<T>): Flow<ApiResponse<T>> = flow {
        emit(
            try {
                request()
            } catch (exception: HttpException) {
                val notFound = exception.code() == HTTP_NOT_FOUND
                ApiResponse.Error(if (notFound) ErrorType.NOT_FOUND else ErrorType.SERVER)
            } catch (exception: IOException) {
                ApiResponse.Error(ErrorType.NO_CONNECTION)
            } catch (exception: JsonParseException) {
                ApiResponse.Error(ErrorType.SERVER)
            }
        )
    }.flowOn(ioDispatcher)

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}
