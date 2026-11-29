package id.santap.core.data.fake

import id.santap.core.data.source.local.entity.FavoriteEntity
import id.santap.core.data.source.local.room.FavoriteDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeFavoriteDao : FavoriteDao {

    private val rows = MutableStateFlow(emptyList<FavoriteEntity>())

    override fun observeAll(): Flow<List<FavoriteEntity>> = rows.map { list -> list.sortedByDescending { it.addedAt } }

    override fun observeIsFavorite(id: String): Flow<Boolean> = rows.map { list -> list.any { it.id == id } }

    override suspend fun insert(favorite: FavoriteEntity) {
        rows.value = rows.value.filterNot { it.id == favorite.id } + favorite
    }

    override suspend fun deleteById(id: String) {
        rows.value = rows.value.filterNot { it.id == id }
    }
}
