package id.santap.core.domain.model

data class Restaurant(
    val id: String,
    val name: String,
    val city: String,
    val description: String,
    val rating: Double,
    val imageUrl: String
)
