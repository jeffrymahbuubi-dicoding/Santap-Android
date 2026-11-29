package id.santap.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class RestaurantListResponse(
    @field:SerializedName("error") val error: Boolean? = null,
    @field:SerializedName("message") val message: String? = null,
    @field:SerializedName("count") val count: Int? = null,
    @field:SerializedName("restaurants") val restaurants: List<RestaurantResponse>? = null
)
