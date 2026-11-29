package id.santap.favorite

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import id.santap.core.domain.usecase.RestaurantUseCase
import id.santap.core.ui.RestaurantItem
import id.santap.core.ui.RestaurantItemMapper
import kotlinx.coroutines.flow.map

class FavoriteViewModel(useCase: RestaurantUseCase) : ViewModel() {

    val favorites: LiveData<List<RestaurantItem>> = useCase.getFavoriteRestaurants()
        .map { RestaurantItemMapper.mapDomainToItems(it) }
        .asLiveData()
}
