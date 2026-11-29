package id.santap.app.detail

import id.santap.core.domain.model.RestaurantDetail
import java.util.Locale

data class RestaurantDetailUi(
    val id: String,
    val name: String,
    val city: String,
    val address: String,
    val rating: String,
    val imageUrl: String,
    val categories: String,
    val description: String,
    val foods: String,
    val drinks: String,
    val reviews: List<ReviewItem>
)

/** [key] identifies a review across list updates: the API sends no review id, so name and date stand in for it. */
data class ReviewItem(val key: String, val name: String, val date: String, val text: String)

object RestaurantDetailUiMapper {

    private const val EMPTY_LIST_TEXT = "-"

    fun mapDomainToUi(input: RestaurantDetail): RestaurantDetailUi = RestaurantDetailUi(
        id = input.id,
        name = input.name,
        city = input.city,
        address = input.address,
        rating = String.format(Locale.US, "%.1f", input.rating),
        imageUrl = input.imageUrl,
        categories = input.categories.joinOrDash(", "),
        description = input.description,
        foods = input.foods.joinOrDash("\n"),
        drinks = input.drinks.joinOrDash("\n"),
        reviews = input.reviews.map {
            ReviewItem(key = "${it.name}|${it.date}", name = it.name, date = it.date, text = it.review)
        }
    )

    private fun List<String>.joinOrDash(separator: String): String =
        if (isEmpty()) EMPTY_LIST_TEXT else joinToString(separator)
}
