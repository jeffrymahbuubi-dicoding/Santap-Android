package id.santap.app.detail

import id.santap.app.fake.SampleData
import id.santap.core.domain.model.Review
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RestaurantDetailUiMapperTest {

    @Test
    fun reviewKeyIsNameAndDate() {
        val ui = RestaurantDetailUiMapper.mapDomainToUi(SampleData.detail)

        assertEquals(listOf("Ani|1 Januari 2026", "Budi|2 Januari 2026"), ui.reviews.map { it.key })
    }

    @Test
    fun editedReviewTextKeepsTheKeyButChangesTheContent() {
        val before = RestaurantDetailUiMapper.mapDomainToUi(SampleData.detail).reviews.first()
        val edited = SampleData.detail.copy(
            reviews = listOf(Review(name = "Ani", review = "Enak sekali", date = "1 Januari 2026"))
        )

        val after = RestaurantDetailUiMapper.mapDomainToUi(edited).reviews.first()

        assertEquals(before.key, after.key)
        assertNotEquals(before, after)
    }

    @Test
    fun emptyListsShowADash() {
        val ui = RestaurantDetailUiMapper.mapDomainToUi(SampleData.detail.copy(foods = emptyList()))

        assertEquals("-", ui.foods)
    }
}
