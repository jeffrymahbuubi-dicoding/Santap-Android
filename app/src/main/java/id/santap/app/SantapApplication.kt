package id.santap.app

import android.app.Application
import id.santap.app.detail.detailModule
import id.santap.app.di.useCaseModule
import id.santap.app.home.homeModule
import id.santap.core.di.coreModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class SantapApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.NONE)
            androidContext(this@SantapApplication)
            modules(coreModules + listOf(useCaseModule, homeModule, detailModule))
        }
    }
}
