package id.santap.core.data.fake

import id.santap.core.data.source.local.entity.RestaurantEntity
import id.santap.core.data.source.local.room.RestaurantDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeRestaurantDao : RestaurantDao() {

    private val rows = MutableStateFlow(emptyList<RestaurantEntity>())

    var replaceCount = 0
        private set

    override fun observeAll(): Flow<List<RestaurantEntity>> = rows

    override suspend fun insertAll(restaurants: List<RestaurantEntity>) {
        val ids = restaurants.map { it.id }.toSet()
        rows.value = (rows.value.filterNot { it.id in ids } + restaurants).sortedBy { it.position }
    }

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }

    override suspend fun replaceAll(restaurants: List<RestaurantEntity>) {
        replaceCount++
        super.replaceAll(restaurants)
    }

    fun seed(restaurants: List<RestaurantEntity>) {
        rows.value = restaurants
    }
}
