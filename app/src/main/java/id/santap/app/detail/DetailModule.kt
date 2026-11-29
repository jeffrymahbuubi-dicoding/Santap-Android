package id.santap.app.detail

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val detailModule = module {
    viewModel { (id: String) -> DetailViewModel(id, get()) }
}
