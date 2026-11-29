package id.santap.favorite

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.usecase.RestaurantUseCase
import id.santap.core.ui.RestaurantItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteViewModelTest {

    @get:Rule
    val instantTasks = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    private class FavoritesOnlyUseCase(val favorites: MutableStateFlow<List<Restaurant>>) : RestaurantUseCase {
        override fun getRestaurants(forceRefresh: Boolean): Flow<Resource<List<Restaurant>>> = emptyFlow()

        override fun searchRestaurants(query: String): Flow<Resource<List<Restaurant>>> = emptyFlow()

        override fun getRestaurantDetail(id: String): Flow<Resource<RestaurantDetail>> = emptyFlow()

        override fun getFavoriteRestaurants(): Flow<List<Restaurant>> = favorites

        override fun isFavorite(id: String): Flow<Boolean> = emptyFlow()

        override suspend fun setFavorite(restaurant: Restaurant, favorite: Boolean) = Unit
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun favouritesAreMappedToListItemsAndFollowTheTable() {
        val table = MutableStateFlow(emptyList<Restaurant>())
        val viewModel = FavoriteViewModel(FavoritesOnlyUseCase(table))
        val seen = mutableListOf<List<RestaurantItem>>()
        viewModel.favorites.observeForever(Observer { seen += it })
        dispatcher.scheduler.runCurrent()
        assertEquals(emptyList<RestaurantItem>(), seen.last())

        table.value = listOf(Restaurant("r1", "Kafe Satu", "Medan", "Teks", 4.0, "url1"))
        dispatcher.scheduler.runCurrent()

        assertEquals(listOf(RestaurantItem("r1", "Kafe Satu", "Medan", "4.0", "url1")), seen.last())
    }
}
