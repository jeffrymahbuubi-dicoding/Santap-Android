package id.santap.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class RestaurantSearchResponse(
    @field:SerializedName("error") val error: Boolean? = null,
    @field:SerializedName("founded") val founded: Int? = null,
    @field:SerializedName("restaurants") val restaurants: List<RestaurantResponse>? = null
)
