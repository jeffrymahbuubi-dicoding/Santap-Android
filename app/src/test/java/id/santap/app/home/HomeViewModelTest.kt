package id.santap.app.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import id.santap.app.fake.FakeRestaurantUseCase
import id.santap.app.fake.MainDispatcherRule
import id.santap.app.fake.SampleData
import id.santap.core.domain.model.Resource
import id.santap.core.ui.RestaurantItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val instantTasks = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val useCase = FakeRestaurantUseCase()
    private val seen = mutableListOf<Resource<List<RestaurantItem>>>()
    private val observer = Observer<Resource<List<RestaurantItem>>> { seen += it }

    @Before
    fun setUp() {
        useCase.restaurants = listOf(SampleData.kafe, SampleData.warung)
    }

    private fun startObserving(): HomeViewModel {
        val viewModel = HomeViewModel(useCase)
        viewModel.restaurants.observeForever(observer)
        mainDispatcher.advanceBy(SETTLED_MS)
        return viewModel
    }

    @Test
    fun blankQueryLoadsTheListWithoutForcingRefresh() {
        startObserving()

        assertEquals(listOf(false), useCase.restaurantCalls)
        assertTrue(useCase.searchCalls.isEmpty())
        val last = seen.last() as Resource.Success
        assertEquals(listOf("r1", "r2"), last.data.map { it.id })
    }

    @Test
    fun searchCallsTheUseCaseOncePerSettledQuery() {
        val viewModel = startObserving()

        viewModel.onQueryChanged("k")
        mainDispatcher.advanceBy(100)
        viewModel.onQueryChanged("ka")
        mainDispatcher.advanceBy(100)
        viewModel.onQueryChanged("kaf")
        mainDispatcher.advanceBy(SETTLED_MS)

        assertEquals(listOf("kaf"), useCase.searchCalls)
        val last = seen.last() as Resource.Success
        assertEquals(listOf("r1"), last.data.map { it.id })
    }

    @Test
    fun clearingTheQueryGoesBackToTheList() {
        val viewModel = startObserving()
        viewModel.onQueryChanged("kaf")
        mainDispatcher.advanceBy(SETTLED_MS)

        viewModel.onQueryChanged("   ")
        mainDispatcher.advanceBy(SETTLED_MS)

        assertEquals(listOf("kaf"), useCase.searchCalls)
        assertEquals(listOf(false, false), useCase.restaurantCalls)
        assertEquals(2, (seen.last() as Resource.Success).data.size)
    }

    @Test
    fun refreshForcesTheRequestWithTheCurrentQuery() {
        val viewModel = startObserving()

        viewModel.refresh()
        mainDispatcher.advanceBy(0)

        assertEquals(listOf(false, true), useCase.restaurantCalls)
    }

    private companion object {
        const val SETTLED_MS = 301L
    }
}
