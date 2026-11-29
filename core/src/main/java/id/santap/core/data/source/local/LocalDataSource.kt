package id.santap.core.data.source.local

import id.santap.core.data.source.local.entity.FavoriteEntity
import id.santap.core.data.source.local.entity.RestaurantEntity
import id.santap.core.data.source.local.room.FavoriteDao
import id.santap.core.data.source.local.room.RestaurantDao
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val restaurantDao: RestaurantDao, private val favoriteDao: FavoriteDao) {

    fun getRestaurants(): Flow<List<RestaurantEntity>> = restaurantDao.observeAll()

    suspend fun replaceRestaurants(restaurants: List<RestaurantEntity>) {
        if (restaurants.isEmpty()) return
        restaurantDao.replaceAll(restaurants)
    }

    fun getFavorites(): Flow<List<FavoriteEntity>> = favoriteDao.observeAll()

    fun isFavorite(id: String): Flow<Boolean> = favoriteDao.observeIsFavorite(id)

    suspend fun addFavorite(favorite: FavoriteEntity) {
        favoriteDao.insert(favorite)
    }

    suspend fun removeFavorite(id: String) {
        favoriteDao.deleteById(id)
    }
}
