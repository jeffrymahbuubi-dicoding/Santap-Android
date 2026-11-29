package id.santap.core.data

import id.santap.core.data.mapper.DataMapper
import id.santap.core.data.source.local.LocalDataSource
import id.santap.core.data.source.remote.RemoteDataSource
import id.santap.core.data.source.remote.network.ApiResponse
import id.santap.core.data.source.remote.response.RestaurantDetailBody
import id.santap.core.data.source.remote.response.RestaurantResponse
import id.santap.core.domain.model.ErrorType
import id.santap.core.domain.model.Resource
import id.santap.core.domain.model.Restaurant
import id.santap.core.domain.model.RestaurantDetail
import id.santap.core.domain.repository.IRestaurantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class RestaurantRepository(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) : IRestaurantRepository {

    override fun getRestaurants(forceRefresh: Boolean): Flow<Resource<List<Restaurant>>> =
        object : NetworkBoundResource<Restaurant, RestaurantResponse>() {
            override fun loadFromDb(): Flow<List<Restaurant>> =
                localDataSource.getRestaurants().map(DataMapper::mapEntitiesToDomain)

            override fun shouldFetch(cached: List<Restaurant>): Boolean = forceRefresh || cached.isEmpty()

            override fun createCall(): Flow<ApiResponse<List<RestaurantResponse>>> = remoteDataSource.getRestaurants()

            override suspend fun saveCallResult(data: List<RestaurantResponse>) {
                localDataSource.replaceRestaurants(DataMapper.mapResponsesToEntities(data))
            }
        }.asFlow()

    override fun searchRestaurants(query: String): Flow<Resource<List<Restaurant>>> =
        remoteDataSource.searchRestaurants(query)
            .map { response -> searchResource(response) }
            .onStart { emit(Resource.Loading()) }

    override fun getRestaurantDetail(id: String): Flow<Resource<RestaurantDetail>> =
        remoteDataSource.getRestaurantDetail(id)
            .map { response -> detailResource(response) }
            .onStart { emit(Resource.Loading()) }

    override fun getFavoriteRestaurants(): Flow<List<Restaurant>> =
        localDataSource.getFavorites().map(DataMapper::mapFavoritesToDomain)

    override fun isFavorite(id: String): Flow<Boolean> = localDataSource.isFavorite(id)

    override suspend fun setFavorite(restaurant: Restaurant, favorite: Boolean) {
        if (favorite) {
            val entity = DataMapper.mapDomainToFavorite(restaurant, System.currentTimeMillis())
            localDataSource.addFavorite(entity)
        } else {
            localDataSource.removeFavorite(restaurant.id)
        }
    }

    private fun searchResource(response: ApiResponse<List<RestaurantResponse>>): Resource<List<Restaurant>> =
        when (response) {
            is ApiResponse.Success -> Resource.Success(DataMapper.mapResponsesToDomain(response.data))
            ApiResponse.Empty -> Resource.Success(emptyList())
            is ApiResponse.Error -> Resource.Error(response.type)
        }

    private fun detailResource(response: ApiResponse<RestaurantDetailBody>): Resource<RestaurantDetail> =
        when (response) {
            is ApiResponse.Success -> DataMapper.mapDetailResponseToDomain(response.data)
                ?.let { Resource.Success(it) }
                ?: Resource.Error(ErrorType.SERVER)

            ApiResponse.Empty -> Resource.Error(ErrorType.NOT_FOUND)

            is ApiResponse.Error -> Resource.Error(response.type)
        }
}
