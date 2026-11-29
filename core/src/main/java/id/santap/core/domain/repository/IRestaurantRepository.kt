package id.santap.core.domain.repository

import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import kotlinx.coroutines.flow.Flow

interface IRestaurantRepository {

    fun getRestaurants(forceRefresh: Boolean = false): Flow<Resource<List<Restaurant>>>

    fun searchRestaurants(query: String): Flow<Resource<List<Restaurant>>>

    fun getRestaurantDetail(id: String): Flow<Resource<RestaurantDetail>>

    fun getFavoriteRestaurants(): Flow<List<Restaurant>>

    fun isFavorite(id: String): Flow<Boolean>

    suspend fun setFavorite(restaurant: Restaurant, favorite: Boolean)
}
