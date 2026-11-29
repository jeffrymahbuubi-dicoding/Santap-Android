package id.santap.core.domain.usecase

import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.repository.IRestaurantRepository
import kotlinx.coroutines.flow.Flow

class RestaurantInteractor(private val repository: IRestaurantRepository) : RestaurantUseCase {

    override fun getRestaurants(forceRefresh: Boolean): Flow<Resource<List<Restaurant>>> =
        repository.getRestaurants(forceRefresh)

    override fun searchRestaurants(query: String): Flow<Resource<List<Restaurant>>> =
        repository.searchRestaurants(query.trim())

    override fun getRestaurantDetail(id: String): Flow<Resource<RestaurantDetail>> = repository.getRestaurantDetail(id)

    override fun getFavoriteRestaurants(): Flow<List<Restaurant>> = repository.getFavoriteRestaurants()

    override fun isFavorite(id: String): Flow<Boolean> = repository.isFavorite(id)

    override suspend fun setFavorite(restaurant: Restaurant, favorite: Boolean) {
        repository.setFavorite(restaurant, favorite)
    }
}
