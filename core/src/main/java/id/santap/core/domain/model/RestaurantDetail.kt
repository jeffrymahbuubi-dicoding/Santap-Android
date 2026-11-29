package id.santap.core.domain.model

data class RestaurantDetail(
    val id: String,
    val name: String,
    val city: String,
    val address: String,
    val description: String,
    val rating: Double,
    val imageUrl: String,
    val categories: List<String>,
    val foods: List<String>,
    val drinks: List<String>,
    val reviews: List<Review>
) {
    fun toRestaurant(): Restaurant = Restaurant(
        id = id,
        name = name,
        city = city,
        description = description,
        rating = rating,
        imageUrl = imageUrl
    )
}
