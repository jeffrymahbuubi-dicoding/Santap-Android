package id.santap.core.data.source.remote.network

import id.santap.core.data.source.remote.response.RestaurantDetailResponse
import id.santap.core.data.source.remote.response.RestaurantListResponse
import id.santap.core.data.source.remote.response.RestaurantSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("list")
    suspend fun getRestaurants(): RestaurantListResponse

    @GET("search")
    suspend fun searchRestaurants(@Query("q") query: String): RestaurantSearchResponse

    @GET("detail/{id}")
    suspend fun getRestaurantDetail(@Path("id") id: String): RestaurantDetailResponse
}
