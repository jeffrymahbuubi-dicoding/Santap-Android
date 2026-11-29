package id.santap.app.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.usecase.RestaurantUseCase
import id.santap.core.ui.RestaurantItem
import id.santap.core.ui.RestaurantItemMapper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class HomeViewModel(private val useCase: RestaurantUseCase) : ViewModel() {

    private val query = MutableStateFlow("")
    private val refreshRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    val restaurants: LiveData<Resource<List<RestaurantItem>>> = merge(
        query
            .map { it.trim() }
            .debounce(SEARCH_DEBOUNCE_MS)
            .distinctUntilChanged()
            .map { Request(it, forceRefresh = false) },
        refreshRequests.map { Request(query.value.trim(), forceRefresh = true) }
    )
        .flatMapLatest { load(it) }
        .map { it.toItems() }
        .asLiveData()

    fun onQueryChanged(text: String) {
        query.value = text
    }

    fun refresh() {
        refreshRequests.tryEmit(Unit)
    }

    private fun load(request: Request): Flow<Resource<List<Restaurant>>> = if (request.query.isEmpty()) {
        useCase.getRestaurants(request.forceRefresh)
    } else {
        useCase.searchRestaurants(request.query)
    }

    private fun Resource<List<Restaurant>>.toItems(): Resource<List<RestaurantItem>> = when (this) {
        is Resource.Loading -> Resource.Loading(data?.let(RestaurantItemMapper::mapDomainToItems))
        is Resource.Success -> Resource.Success(RestaurantItemMapper.mapDomainToItems(data))
        is Resource.Error -> Resource.Error(type, data?.let(RestaurantItemMapper::mapDomainToItems))
    }

    private data class Request(val query: String, val forceRefresh: Boolean)

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
