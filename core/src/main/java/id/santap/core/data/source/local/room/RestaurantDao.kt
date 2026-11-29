package id.santap.core.data.source.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import id.santap.core.data.source.local.entity.RestaurantEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RestaurantDao {

    @Query("SELECT * FROM restaurant ORDER BY position ASC")
    abstract fun observeAll(): Flow<List<RestaurantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(restaurants: List<RestaurantEntity>)

    @Query("DELETE FROM restaurant")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun replaceAll(restaurants: List<RestaurantEntity>) {
        deleteAll()
        insertAll(restaurants)
    }
}
