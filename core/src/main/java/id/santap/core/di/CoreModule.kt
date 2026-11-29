package id.santap.core.di

import androidx.room.Room
import id.santap.core.BuildConfig
import id.santap.core.data.RestaurantRepository
import id.santap.core.data.source.local.LocalDataSource
import id.santap.core.data.source.local.room.RestaurantDatabase
import id.santap.core.data.source.local.security.DatabasePassphrase
import id.santap.core.data.source.local.security.KeystorePassphraseCipher
import id.santap.core.data.source.local.security.PreferencePassphraseStore
import id.santap.core.data.source.remote.RemoteDataSource
import id.santap.core.data.source.remote.network.ApiPins
import id.santap.core.data.source.remote.network.ApiService
import id.santap.core.domain.repository.IRestaurantRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://restaurant-api.dicoding.dev/"
private const val DATABASE_NAME = "santap.db"
private const val TIMEOUT_SECONDS = 30L
private const val SQLCIPHER_LIBRARY = "sqlcipher"

const val IO_DISPATCHER = "io"

val databaseModule = module {
    single {
        val context = androidContext()
        DatabasePassphrase(
            store = PreferencePassphraseStore(context),
            cipher = KeystorePassphraseCipher(),
            databaseExists = { context.getDatabasePath(DATABASE_NAME).exists() },
            deleteDatabase = { context.deleteDatabase(DATABASE_NAME) }
        )
    }
    single {
        System.loadLibrary(SQLCIPHER_LIBRARY)
        val factory = SupportOpenHelperFactory(get<DatabasePassphrase>().get())
        Room.databaseBuilder(androidContext(), RestaurantDatabase::class.java, DATABASE_NAME)
            .openHelperFactory(factory)
            .build()
    }
    factory { get<RestaurantDatabase>().restaurantDao() }
    factory { get<RestaurantDatabase>().favoriteDao() }
}

val networkModule = module {
    single {
        val builder = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .certificatePinner(ApiPins.certificatePinner())
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
        }
        builder.build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(get())
            .build()
    }
    single { get<Retrofit>().create(ApiService::class.java) }
}

val repositoryModule = module {
    single<CoroutineDispatcher>(named(IO_DISPATCHER)) { Dispatchers.IO }
    single { RemoteDataSource(get(), get(named(IO_DISPATCHER))) }
    single { LocalDataSource(get(), get()) }
    single<IRestaurantRepository> { RestaurantRepository(get(), get()) }
}

val coreModules = listOf(databaseModule, networkModule, repositoryModule)
