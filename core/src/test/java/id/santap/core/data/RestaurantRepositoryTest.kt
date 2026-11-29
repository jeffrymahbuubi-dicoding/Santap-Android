package id.santap.core.data

import id.santap.core.data.fake.CountingDispatcher
import id.santap.core.data.fake.FakeApiService
import id.santap.core.data.fake.FakeFavoriteDao
import id.santap.core.data.fake.FakeRestaurantDao
import id.santap.core.data.source.local.LocalDataSource
import id.santap.core.data.source.local.entity.RestaurantEntity
import id.santap.core.data.source.remote.RemoteDataSource
import id.santap.core.data.source.remote.response.RestaurantDetailBody
import id.santap.core.data.source.remote.response.RestaurantDetailResponse
import id.santap.core.data.source.remote.response.RestaurantListResponse
import id.santap.core.data.source.remote.response.RestaurantResponse
import id.santap.core.data.source.remote.response.RestaurantSearchResponse
import id.santap.core.domain.model.ErrorType
import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class RestaurantRepositoryTest {

    private val api = FakeApiService()
    private val restaurantDao = FakeRestaurantDao()
    private val favoriteDao = FakeFavoriteDao()
    private val dispatcher = CountingDispatcher()
    private val repository = RestaurantRepository(
        RemoteDataSource(api, dispatcher),
        LocalDataSource(restaurantDao, favoriteDao)
    )

    private val cached = listOf(
        RestaurantEntity("c1", "Lama Satu", "Medan", "Teks", 4.0, "url1", 0),
        RestaurantEntity("c2", "Lama Dua", "Bali", "Teks", 3.5, "url2", 1)
    )

    private fun apiRows() = listOf(
        RestaurantResponse("n1", "Baru Satu", "Teks", "11", "Aceh", 4.7),
        RestaurantResponse("n2", "Baru Dua", "Teks", "12", "Riau", 4.1)
    )

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "{}".toResponseBody()))

    private val sample = Restaurant("r1", "Kafe", "Medan", "Teks", 4.0, "url")

    @Test
    fun emptyCacheFetchesSavesAndEmitsTheCache() = runTest {
        api.onList = { RestaurantListResponse(restaurants = apiRows()) }

        val emitted = repository.getRestaurants().take(2).toList()

        assertEquals(1, api.listCalls)
        assertEquals(1, restaurantDao.replaceCount)
        assertTrue(emitted[0] is Resource.Loading)
        val success = emitted[1] as Resource.Success
        assertEquals(listOf("n1", "n2"), success.data.map { it.id })
        assertEquals("https://restaurant-api.dicoding.dev/images/medium/11", success.data[0].imageUrl)
    }

    @Test
    fun filledCacheDoesNotCallTheApi() = runTest {
        restaurantDao.seed(cached)

        val emitted = repository.getRestaurants().take(2).toList()

        assertEquals(0, api.listCalls)
        assertEquals(listOf("c1", "c2"), (emitted[1] as Resource.Success).data.map { it.id })
    }

    @Test
    fun forcedRefreshCallsTheApiAndReplacesTheCache() = runTest {
        restaurantDao.seed(cached)
        api.onList = { RestaurantListResponse(restaurants = apiRows()) }

        val emitted = repository.getRestaurants(forceRefresh = true).take(2).toList()

        assertEquals(1, api.listCalls)
        assertEquals(listOf("n1", "n2"), (emitted[1] as Resource.Success).data.map { it.id })
    }

    @Test
    fun apiErrorWithCacheReturnsTheCacheInTheError() = runTest {
        restaurantDao.seed(cached)
        api.onList = { throw IOException() }

        val emitted = repository.getRestaurants(forceRefresh = true).toList()

        val error = emitted.last() as Resource.Error
        assertEquals(ErrorType.NO_CONNECTION, error.type)
        assertEquals(listOf("c1", "c2"), error.data?.map { it.id })
    }

    @Test
    fun apiErrorWithoutCacheHasNoData() = runTest {
        api.onList = { throw httpError(500) }

        val emitted = repository.getRestaurants().toList()

        assertEquals(2, emitted.size)
        val error = emitted.last() as Resource.Error
        assertEquals(ErrorType.SERVER, error.type)
        assertEquals(null, error.data)
    }

    @Test
    fun emptyAnswerKeepsTheCachedRows() = runTest {
        restaurantDao.seed(cached)
        api.onList = { RestaurantListResponse(restaurants = emptyList()) }

        val emitted = repository.getRestaurants(forceRefresh = true).take(2).toList()

        assertEquals(1, api.listCalls)
        assertEquals(0, restaurantDao.replaceCount)
        assertEquals(listOf("c1", "c2"), (emitted[1] as Resource.Success).data.map { it.id })
        assertEquals(listOf("c1", "c2"), restaurantDao.observeAll().first().map { it.id })
    }

    @Test
    fun emptyAnswerWithoutCacheIsAnEmptySuccessAndWritesNothing() = runTest {
        api.onList = { RestaurantListResponse(restaurants = emptyList()) }

        val emitted = repository.getRestaurants().take(2).toList()

        assertTrue(emitted[0] is Resource.Loading)
        assertEquals(Resource.Success(emptyList<Restaurant>()), emitted[1])
        assertEquals(0, restaurantDao.replaceCount)
    }

    @Test
    fun answerWithOnlyUnusableRowsKeepsTheCache() = runTest {
        restaurantDao.seed(cached)
        api.onList = { RestaurantListResponse(restaurants = listOf(RestaurantResponse(id = null, name = null))) }

        val emitted = repository.getRestaurants(forceRefresh = true).take(2).toList()

        assertEquals(0, restaurantDao.replaceCount)
        assertEquals(listOf("c1", "c2"), (emitted[1] as Resource.Success).data.map { it.id })
    }

    @Test
    fun errorKeepsTheCachedRowsInTheDatabase() = runTest {
        restaurantDao.seed(cached)
        api.onList = { throw httpError(500) }

        repository.getRestaurants(forceRefresh = true).toList()

        assertEquals(0, restaurantDao.replaceCount)
        assertEquals(listOf("c1", "c2"), restaurantDao.observeAll().first().map { it.id })
    }

    @Test
    fun remoteCallsRunOnTheInjectedDispatcher() = runTest {
        api.onList = { RestaurantListResponse(restaurants = apiRows()) }
        api.onSearch = { RestaurantSearchResponse(founded = 2, restaurants = apiRows()) }
        api.onDetail = { RestaurantDetailResponse(restaurant = RestaurantDetailBody(id = it, name = "Kafe")) }

        repository.getRestaurants().take(2).toList()
        val afterList = dispatcher.dispatchCount
        repository.searchRestaurants("kafe").toList()
        val afterSearch = dispatcher.dispatchCount
        repository.getRestaurantDetail("r1").toList()

        assertTrue(afterList > 0)
        assertTrue(afterSearch > afterList)
        assertTrue(dispatcher.dispatchCount > afterSearch)
    }

    @Test
    fun searchSuccessMapsRows() = runTest {
        api.onSearch = { RestaurantSearchResponse(founded = 2, restaurants = apiRows()) }

        val emitted = repository.searchRestaurants("kafe").toList()

        assertEquals(listOf("kafe"), api.searchedQueries)
        assertTrue(emitted[0] is Resource.Loading)
        assertEquals(listOf("n1", "n2"), (emitted[1] as Resource.Success).data.map { it.id })
    }

    @Test
    fun searchWithoutMatchIsAnEmptySuccess() = runTest {
        api.onSearch = { RestaurantSearchResponse(founded = 0, restaurants = emptyList()) }

        val result = repository.searchRestaurants("zzzz").toList().last()

        assertEquals(Resource.Success(emptyList<Restaurant>()), result)
    }

    @Test
    fun searchErrorIsTyped() = runTest {
        api.onSearch = { throw IOException() }

        val result = repository.searchRestaurants("kafe").toList().last()

        assertEquals(Resource.Error<List<Restaurant>>(ErrorType.NO_CONNECTION), result)
    }

    @Test
    fun detailSuccessMapsTheBody() = runTest {
        api.onDetail = {
            RestaurantDetailResponse(restaurant = RestaurantDetailBody(id = it, name = "Kafe", pictureId = "14"))
        }

        val result = repository.getRestaurantDetail("r1").toList().last() as Resource.Success

        assertEquals("r1", result.data.id)
        assertEquals("https://restaurant-api.dicoding.dev/images/medium/14", result.data.imageUrl)
    }

    @Test
    fun detailNotFoundIsTyped() = runTest {
        api.onDetail = { throw httpError(404) }

        val result = repository.getRestaurantDetail("nope").toList().last()

        assertEquals(ErrorType.NOT_FOUND, (result as Resource.Error).type)
    }

    @Test
    fun detailWithoutBodyIsNotFound() = runTest {
        api.onDetail = { RestaurantDetailResponse(error = false) }

        val result = repository.getRestaurantDetail("r1").toList().last()

        assertEquals(ErrorType.NOT_FOUND, (result as Resource.Error).type)
    }

    @Test
    fun favoriteOnAndOff() = runTest {
        assertFalse(repository.isFavorite("r1").first())

        repository.setFavorite(sample, true)

        assertTrue(repository.isFavorite("r1").first())
        assertEquals(listOf(sample), repository.getFavoriteRestaurants().first())

        repository.setFavorite(sample, false)

        assertFalse(repository.isFavorite("r1").first())
        assertTrue(repository.getFavoriteRestaurants().first().isEmpty())
    }
}
