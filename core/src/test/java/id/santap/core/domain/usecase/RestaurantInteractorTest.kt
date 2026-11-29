package id.santap.core.domain.usecase

import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.repository.IRestaurantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RestaurantInteractorTest {

    private val sample = Restaurant("r1", "Kafe", "Medan", "Teks", 4.0, "url")

    private class RecordingRepository : IRestaurantRepository {
        var forceRefreshSeen: Boolean? = null
        var queries = emptyList<String>()
        var requestedDetail: String? = null
        var favoriteCall: Pair<Restaurant, Boolean>? = null
        val favorites = MutableStateFlow(emptyList<Restaurant>())

        override fun getRestaurants(forceRefresh: Boolean): Flow<Resource<List<Restaurant>>> {
            forceRefreshSeen = forceRefresh
            return flowOf(Resource.Success(emptyList()))
        }

        override fun searchRestaurants(query: String): Flow<Resource<List<Restaurant>>> {
            queries = queries + query
            return flowOf(Resource.Success(emptyList()))
        }

        override fun getRestaurantDetail(id: String): Flow<Resource<RestaurantDetail>> {
            requestedDetail = id
            return flowOf(Resource.Loading())
        }

        override fun getFavoriteRestaurants(): Flow<List<Restaurant>> = favorites

        override fun isFavorite(id: String): Flow<Boolean> = flowOf(true)

        override suspend fun setFavorite(restaurant: Restaurant, favorite: Boolean) {
            favoriteCall = restaurant to favorite
        }
    }

    private val repository = RecordingRepository()
    private val interactor = RestaurantInteractor(repository)

    @Test
    fun getRestaurantsPassesTheRefreshFlag() = runTest {
        interactor.getRestaurants(true).first()

        assertEquals(true, repository.forceRefreshSeen)
    }

    @Test
    fun searchTrimsTheQuery() = runTest {
        interactor.searchRestaurants("  kafe \n").first()

        assertEquals(listOf("kafe"), repository.queries)
    }

    @Test
    fun detailDelegatesTheId() = runTest {
        interactor.getRestaurantDetail("r9").first()

        assertEquals("r9", repository.requestedDetail)
    }

    @Test
    fun favoritesAndFlagComeFromTheRepository() = runTest {
        repository.favorites.value = listOf(sample)

        assertEquals(listOf(sample), interactor.getFavoriteRestaurants().first())
        assertTrue(interactor.isFavorite("r1").first())
    }

    @Test
    fun setFavoriteDelegates() = runTest {
        interactor.setFavorite(sample, false)

        assertEquals(sample to false, repository.favoriteCall)
    }
}
