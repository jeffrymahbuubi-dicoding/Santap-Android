package id.santap.core.ui

import id.santap.core.domain.model.Restaurant
import java.util.Locale

object RestaurantItemMapper {

    fun mapDomainToItems(input: List<Restaurant>): List<RestaurantItem> = input.map {
        RestaurantItem(
            id = it.id,
            name = it.name,
            city = it.city,
            rating = String.format(Locale.US, "%.1f", it.rating),
            imageUrl = it.imageUrl
        )
    }
}
