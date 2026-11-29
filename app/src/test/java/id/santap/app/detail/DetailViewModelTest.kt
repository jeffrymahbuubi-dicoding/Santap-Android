package id.santap.app.detail

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import id.santap.app.fake.FakeRestaurantUseCase
import id.santap.app.fake.MainDispatcherRule
import id.santap.app.fake.SampleData
import id.santap.core.domain.model.Resource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {

    @get:Rule
    val instantTasks = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val useCase = FakeRestaurantUseCase()
    private val details = mutableListOf<Resource<RestaurantDetailUi>>()

    private fun createViewModel(): DetailViewModel {
        val viewModel = DetailViewModel(SampleData.detail.id, useCase)
        viewModel.detail.observeForever(Observer { details += it })
        viewModel.isFavorite.observeForever(Observer { })
        mainDispatcher.advanceBy(0)
        return viewModel
    }

    @Test
    fun loadsTheDetailOfTheRequestedId() {
        useCase.detail = SampleData.detail
        createViewModel()

        assertEquals(listOf("r1"), useCase.detailCalls)
        val success = details.last() as Resource.Success
        assertEquals("Kafe Satu", success.data.name)
        assertEquals("4.0", success.data.rating)
    }

    @Test
    fun toggleWritesTheOppositeOfTheCurrentState() {
        useCase.detail = SampleData.detail
        val viewModel = createViewModel()

        viewModel.toggleFavorite()
        mainDispatcher.advanceBy(0)
        viewModel.toggleFavorite()
        mainDispatcher.advanceBy(0)

        assertEquals(
            listOf(SampleData.kafe to true, SampleData.kafe to false),
            useCase.favoriteWrites
        )
    }

    @Test
    fun toggleBeforeTheDetailArrivedWritesNothing() {
        useCase.detail = null
        val viewModel = createViewModel()

        viewModel.toggleFavorite()
        mainDispatcher.advanceBy(0)

        assertTrue(useCase.favoriteWrites.isEmpty())
    }

    @Test
    fun retryLoadsTheDetailAgain() {
        useCase.detail = null
        val viewModel = createViewModel()
        assertEquals(1, useCase.detailCalls.size)

        useCase.detail = SampleData.detail
        viewModel.retry()
        mainDispatcher.advanceBy(0)

        assertEquals(listOf("r1", "r1"), useCase.detailCalls)
        assertTrue(details.last() is Resource.Success)
    }
}
