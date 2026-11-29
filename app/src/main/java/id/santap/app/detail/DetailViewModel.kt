package id.santap.app.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.usecase.RestaurantUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModel(val restaurantId: String, private val useCase: RestaurantUseCase) : ViewModel() {

    private val reloadCount = MutableStateFlow(0)
    private var loadedDetail: RestaurantDetail? = null

    val detail: LiveData<Resource<RestaurantDetailUi>> = reloadCount
        .flatMapLatest { useCase.getRestaurantDetail(restaurantId) }
        .onEach { if (it is Resource.Success) loadedDetail = it.data }
        .map { it.toUi() }
        .asLiveData()

    val isFavorite: LiveData<Boolean> = useCase.isFavorite(restaurantId).asLiveData()

    fun toggleFavorite() {
        val restaurant = loadedDetail?.toRestaurant() ?: return
        val currentlyFavorite = isFavorite.value == true
        viewModelScope.launch { useCase.setFavorite(restaurant, !currentlyFavorite) }
    }

    fun retry() {
        reloadCount.value += 1
    }

    private fun Resource<RestaurantDetail>.toUi(): Resource<RestaurantDetailUi> = when (this) {
        is Resource.Loading -> Resource.Loading(data?.let(RestaurantDetailUiMapper::mapDomainToUi))
        is Resource.Success -> Resource.Success(RestaurantDetailUiMapper.mapDomainToUi(data))
        is Resource.Error -> Resource.Error(type, data?.let(RestaurantDetailUiMapper::mapDomainToUi))
    }
}
