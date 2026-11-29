package id.santap.app.di

import id.santap.core.domain.usecase.RestaurantInteractor
import id.santap.core.domain.usecase.RestaurantUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory<RestaurantUseCase> { RestaurantInteractor(get()) }
}
