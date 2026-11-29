package id.santap.app.fake

import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.model.Review

object SampleData {

    val kafe = Restaurant("r1", "Kafe Satu", "Medan", "Teks satu", 4.0, "url1")
    val warung = Restaurant("r2", "Warung Dua", "Bandung", "Teks dua", 3.5, "url2")

    val detail = RestaurantDetail(
        id = "r1",
        name = "Kafe Satu",
        city = "Medan",
        address = "Jl. Contoh 1",
        description = "Teks satu",
        rating = 4.0,
        imageUrl = "url1",
        categories = listOf("Kafe"),
        foods = listOf("Roti"),
        drinks = listOf("Teh"),
        reviews = listOf(
            Review(name = "Ani", review = "Enak", date = "1 Januari 2026"),
            Review(name = "Budi", review = "Murah", date = "2 Januari 2026")
        )
    )
}
