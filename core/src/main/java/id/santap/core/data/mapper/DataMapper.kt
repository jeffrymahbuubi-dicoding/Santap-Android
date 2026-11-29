package id.santap.core.data.mapper

import id.santap.core.data.source.local.entity.FavoriteEntity
import id.santap.core.data.source.local.entity.RestaurantEntity
import id.santap.core.data.source.remote.response.NamedItemResponse
import id.santap.core.data.source.remote.response.RestaurantDetailBody
import id.santap.core.data.source.remote.response.RestaurantResponse
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.model.Review

object DataMapper {

    private const val IMAGE_BASE_URL = "https://restaurant-api.dicoding.dev/images/medium/"

    fun mapResponsesToEntities(input: List<RestaurantResponse>): List<RestaurantEntity> =
        input.mapNotNull(::toRestaurant).mapIndexed { index, restaurant ->
            RestaurantEntity(
                id = restaurant.id,
                name = restaurant.name,
                city = restaurant.city,
                description = restaurant.description,
                rating = restaurant.rating,
                imageUrl = restaurant.imageUrl,
                position = index
            )
        }

    fun mapResponsesToDomain(input: List<RestaurantResponse>): List<Restaurant> = input.mapNotNull(::toRestaurant)

    fun mapEntitiesToDomain(input: List<RestaurantEntity>): List<Restaurant> = input.map {
        Restaurant(
            id = it.id,
            name = it.name,
            city = it.city,
            description = it.description,
            rating = it.rating,
            imageUrl = it.imageUrl
        )
    }

    fun mapFavoritesToDomain(input: List<FavoriteEntity>): List<Restaurant> = input.map {
        Restaurant(
            id = it.id,
            name = it.name,
            city = it.city,
            description = it.description,
            rating = it.rating,
            imageUrl = it.imageUrl
        )
    }

    fun mapDomainToFavorite(input: Restaurant, addedAt: Long): FavoriteEntity = FavoriteEntity(
        id = input.id,
        name = input.name,
        city = input.city,
        description = input.description,
        rating = input.rating,
        imageUrl = input.imageUrl,
        addedAt = addedAt
    )

    fun mapDetailResponseToDomain(input: RestaurantDetailBody): RestaurantDetail? {
        val id = input.id?.takeIf { it.isNotBlank() }
        val name = input.name?.takeIf { it.isNotBlank() }
        if (id == null || name == null) return null
        return RestaurantDetail(
            id = id,
            name = name,
            city = input.city.orEmpty(),
            address = input.address.orEmpty(),
            description = input.description.orEmpty(),
            rating = input.rating ?: 0.0,
            imageUrl = imageUrl(input.pictureId),
            categories = names(input.categories),
            foods = names(input.menus?.foods),
            drinks = names(input.menus?.drinks),
            reviews = input.customerReviews.orEmpty().map {
                Review(name = it.name.orEmpty(), review = it.review.orEmpty(), date = it.date.orEmpty())
            }
        )
    }

    private fun toRestaurant(input: RestaurantResponse): Restaurant? {
        val id = input.id?.takeIf { it.isNotBlank() }
        val name = input.name?.takeIf { it.isNotBlank() }
        if (id == null || name == null) return null
        return Restaurant(
            id = id,
            name = name,
            city = input.city.orEmpty(),
            description = input.description.orEmpty(),
            rating = input.rating ?: 0.0,
            imageUrl = imageUrl(input.pictureId)
        )
    }

    private fun names(input: List<NamedItemResponse>?): List<String> =
        input.orEmpty().mapNotNull { item -> item.name?.takeIf { it.isNotBlank() } }

    private fun imageUrl(pictureId: String?): String = if (pictureId.isNullOrBlank()) "" else IMAGE_BASE_URL + pictureId
}
