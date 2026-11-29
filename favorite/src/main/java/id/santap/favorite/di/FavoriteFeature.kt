package id.santap.favorite.di

import org.koin.core.context.loadKoinModules

/** Registers the Koin module of the dynamic feature once per process, however often the fragment is attached. */
object FavoriteFeature {

    private val module = lazy { loadKoinModules(favoriteModule) }

    fun load() {
        module.value
    }
}
