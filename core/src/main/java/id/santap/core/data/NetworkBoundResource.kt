package id.santap.core.data

import id.santap.core.data.source.remote.network.ApiResponse
import id.santap.core.domain.model.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

abstract class NetworkBoundResource<ItemType, RemoteItemType> {

    protected abstract fun loadFromDb(): Flow<List<ItemType>>

    protected abstract fun shouldFetch(cached: List<ItemType>): Boolean

    protected abstract fun createCall(): Flow<ApiResponse<List<RemoteItemType>>>

    protected abstract suspend fun saveCallResult(data: List<RemoteItemType>)

    fun asFlow(): Flow<Resource<List<ItemType>>> = flow {
        emit(Resource.Loading())
        val cached = loadFromDb().first()
        if (!shouldFetch(cached)) {
            emitAll(streamCache())
            return@flow
        }
        when (val response = createCall().first()) {
            is ApiResponse.Success -> {
                saveCallResult(response.data)
                emitAll(streamCache())
            }

            // An empty answer is not a reason to wipe the cache: whatever is stored stays and is shown.
            ApiResponse.Empty -> emitAll(streamCache())

            is ApiResponse.Error -> emit(Resource.Error(response.type, cached.takeIf { it.isNotEmpty() }))
        }
    }

    private fun streamCache(): Flow<Resource<List<ItemType>>> = loadFromDb().map { Resource.Success(it) }
}
