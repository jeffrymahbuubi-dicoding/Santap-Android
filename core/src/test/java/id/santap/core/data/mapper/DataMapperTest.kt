package id.santap.core.data.mapper

import id.santap.core.data.source.local.entity.FavoriteEntity
import id.santap.core.data.source.local.entity.RestaurantEntity
import id.santap.core.data.source.remote.response.MenusResponse
import id.santap.core.data.source.remote.response.NamedItemResponse
import id.santap.core.data.source.remote.response.RestaurantDetailBody
import id.santap.core.data.source.remote.response.RestaurantResponse
import id.santap.core.data.source.remote.response.ReviewResponse
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.Review
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DataMapperTest {

    private val complete = RestaurantResponse(
        id = "r1",
        name = "Kafe Satu",
        description = "Deskripsi",
        pictureId = "14",
        city = "Medan",
        rating = 4.2
    )

    @Test
    fun responsesToDomainBuildsImageUrlFromPictureId() {
        val result = DataMapper.mapResponsesToDomain(listOf(complete))

        val expected = Restaurant(
            id = "r1",
            name = "Kafe Satu",
            city = "Medan",
            description = "Deskripsi",
            rating = 4.2,
            imageUrl = "https://restaurant-api.dicoding.dev/images/medium/14"
        )
        assertEquals(listOf(expected), result)
    }

    @Test
    fun responsesToDomainDropsRowsWithoutIdOrName() {
        val input = listOf(
            complete,
            complete.copy(id = null),
            complete.copy(name = null),
            complete.copy(id = " "),
            complete.copy(id = "r2", name = "")
        )

        assertEquals(listOf("r1"), DataMapper.mapResponsesToDomain(input).map { it.id })
    }

    @Test
    fun responsesToDomainFillsMissingOptionalFields() {
        val input = RestaurantResponse(id = "r3", name = "Warung")

        val result = DataMapper.mapResponsesToDomain(listOf(input)).single()

        assertEquals("", result.city)
        assertEquals("", result.description)
        assertEquals(0.0, result.rating, 0.0)
        assertEquals("", result.imageUrl)
    }

    @Test
    fun responsesToEntitiesKeepsOrderAsPositionAfterDroppingRows() {
        val input = listOf(
            complete.copy(id = "a"),
            complete.copy(id = null),
            complete.copy(id = "b"),
            complete.copy(id = "c")
        )

        val result = DataMapper.mapResponsesToEntities(input)

        assertEquals(listOf("a", "b", "c"), result.map { it.id })
        assertEquals(listOf(0, 1, 2), result.map { it.position })
    }

    @Test
    fun entitiesToDomainCopiesEveryField() {
        val entity = RestaurantEntity("r1", "Kafe", "Medan", "Teks", 3.9, "url", 5)

        val result = DataMapper.mapEntitiesToDomain(listOf(entity)).single()

        assertEquals(Restaurant("r1", "Kafe", "Medan", "Teks", 3.9, "url"), result)
    }

    @Test
    fun favoriteRoundTripKeepsFieldsAndTimestamp() {
        val restaurant = Restaurant("r1", "Kafe", "Medan", "Teks", 3.9, "url")

        val entity = DataMapper.mapDomainToFavorite(restaurant, 1234L)

        assertEquals(FavoriteEntity("r1", "Kafe", "Medan", "Teks", 3.9, "url", 1234L), entity)
        assertEquals(listOf(restaurant), DataMapper.mapFavoritesToDomain(listOf(entity)))
    }

    @Test
    fun detailResponseMapsMenusCategoriesAndReviews() {
        val body = RestaurantDetailBody(
            id = "r1",
            name = "Kafe Satu",
            description = "Deskripsi",
            city = "Medan",
            address = "Jl. Pandanaran",
            pictureId = "14",
            rating = 4.5,
            categories = listOf(NamedItemResponse("Italia"), NamedItemResponse(null), NamedItemResponse("Bali")),
            menus = MenusResponse(
                foods = listOf(NamedItemResponse("Paket rosemary")),
                drinks = listOf(NamedItemResponse("Es teh"), NamedItemResponse(" "))
            ),
            customerReviews = listOf(ReviewResponse("Ahmad", "Enak", "13 November 2019"))
        )

        val result = DataMapper.mapDetailResponseToDomain(body)

        assertEquals("Jl. Pandanaran", result?.address)
        assertEquals("https://restaurant-api.dicoding.dev/images/medium/14", result?.imageUrl)
        assertEquals(listOf("Italia", "Bali"), result?.categories)
        assertEquals(listOf("Paket rosemary"), result?.foods)
        assertEquals(listOf("Es teh"), result?.drinks)
        assertEquals(listOf(Review("Ahmad", "Enak", "13 November 2019")), result?.reviews)
    }

    @Test
    fun detailResponseWithMissingListsGivesEmptyLists() {
        val result = DataMapper.mapDetailResponseToDomain(RestaurantDetailBody(id = "r1", name = "Kafe"))

        assertEquals(emptyList<String>(), result?.categories)
        assertEquals(emptyList<String>(), result?.foods)
        assertEquals(emptyList<String>(), result?.drinks)
        assertEquals(emptyList<Review>(), result?.reviews)
    }

    @Test
    fun detailResponseWithoutIdOrNameIsNull() {
        assertNull(DataMapper.mapDetailResponseToDomain(RestaurantDetailBody(name = "Kafe")))
        assertNull(DataMapper.mapDetailResponseToDomain(RestaurantDetailBody(id = "r1")))
    }
}
