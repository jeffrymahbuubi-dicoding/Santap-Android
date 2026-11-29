package id.santap.core.data.source.remote.response

import com.google.gson.annotations.SerializedName

data class RestaurantDetailResponse(
    @field:SerializedName("error") val error: Boolean? = null,
    @field:SerializedName("message") val message: String? = null,
    @field:SerializedName("restaurant") val restaurant: RestaurantDetailBody? = null
)

data class RestaurantDetailBody(
    @field:SerializedName("id") val id: String? = null,
    @field:SerializedName("name") val name: String? = null,
    @field:SerializedName("description") val description: String? = null,
    @field:SerializedName("city") val city: String? = null,
    @field:SerializedName("address") val address: String? = null,
    @field:SerializedName("pictureId") val pictureId: String? = null,
    @field:SerializedName("rating") val rating: Double? = null,
    @field:SerializedName("categories") val categories: List<NamedItemResponse>? = null,
    @field:SerializedName("menus") val menus: MenusResponse? = null,
    @field:SerializedName("customerReviews") val customerReviews: List<ReviewResponse>? = null
)

data class NamedItemResponse(@field:SerializedName("name") val name: String? = null)

data class MenusResponse(
    @field:SerializedName("foods") val foods: List<NamedItemResponse>? = null,
    @field:SerializedName("drinks") val drinks: List<NamedItemResponse>? = null
)

data class ReviewResponse(
    @field:SerializedName("name") val name: String? = null,
    @field:SerializedName("review") val review: String? = null,
    @field:SerializedName("date") val date: String? = null
)
