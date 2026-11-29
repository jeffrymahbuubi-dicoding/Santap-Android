package id.santap.app.fake

import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.usecase.RestaurantUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

/** Records every call so a test can assert what the ViewModel asked for; the favourite flag behaves like the table. */
class FakeRestaurantUseCase : RestaurantUseCase {

    val restaurantCalls = mutableListOf<Boolean>()
    val searchCalls = mutableListOf<String>()
    val detailCalls = mutableListOf<String>()
    val favoriteWrites = mutableListOf<Pair<Restaurant, Boolean>>()
    val favoriteState = MutableStateFlow(false)

    var restaurants: List<Restaurant> = emptyList()
    var detail: RestaurantDetail? = null

    override fun getRestaurants(forceRefresh: Boolean): Flow<Resource<List<Restaurant>>> {
        restaurantCalls += forceRefresh
        return flowOf(Resource.Success(restaurants))
    }

    override fun searchRestaurants(query: String): Flow<Resource<List<Restaurant>>> {
        searchCalls += query
        return flowOf(Resource.Success(restaurants.filter { it.name.contains(query, ignoreCase = true) }))
    }

    override fun getRestaurantDetail(id: String): Flow<Resource<RestaurantDetail>> {
        detailCalls += id
        val loaded = detail
        return flowOf(if (loaded == null) Resource.Loading() else Resource.Success(loaded))
    }

    override fun getFavoriteRestaurants(): Flow<List<Restaurant>> = flowOf(emptyList())

    override fun isFavorite(id: String): Flow<Boolean> = favoriteState

    override suspend fun setFavorite(restaurant: Restaurant, favorite: Boolean) {
        favoriteWrites += restaurant to favorite
        favoriteState.value = favorite
    }
}
