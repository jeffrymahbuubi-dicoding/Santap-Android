package id.santap.core.data.fake

import id.santap.core.data.source.remote.network.ApiService
import id.santap.core.data.source.remote.response.RestaurantDetailResponse
import id.santap.core.data.source.remote.response.RestaurantListResponse
import id.santap.core.data.source.remote.response.RestaurantSearchResponse

class FakeApiService : ApiService {

    var onList: () -> RestaurantListResponse = { RestaurantListResponse() }
    var onSearch: (String) -> RestaurantSearchResponse = { RestaurantSearchResponse() }
    var onDetail: (String) -> RestaurantDetailResponse = { RestaurantDetailResponse() }

    var listCalls = 0
        private set
    var searchedQueries = emptyList<String>()
        private set

    override suspend fun getRestaurants(): RestaurantListResponse {
        listCalls++
        return onList()
    }

    override suspend fun searchRestaurants(query: String): RestaurantSearchResponse {
        searchedQueries = searchedQueries + query
        return onSearch(query)
    }

    override suspend fun getRestaurantDetail(id: String): RestaurantDetailResponse = onDetail(id)
}
