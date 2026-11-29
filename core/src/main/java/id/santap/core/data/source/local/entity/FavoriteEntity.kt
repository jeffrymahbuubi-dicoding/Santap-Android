package id.santap.core.data.source.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val city: String,
    val description: String,
    val rating: Double,
    val imageUrl: String,
    val addedAt: Long
)
