package id.santap.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class RestaurantResponse(
    @field:SerializedName("id") val id: String? = null,
    @field:SerializedName("name") val name: String? = null,
    @field:SerializedName("description") val description: String? = null,
    @field:SerializedName("pictureId") val pictureId: String? = null,
    @field:SerializedName("city") val city: String? = null,
    @field:SerializedName("rating") val rating: Double? = null
)
