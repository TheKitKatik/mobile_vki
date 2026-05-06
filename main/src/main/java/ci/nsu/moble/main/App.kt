package ci.nsu.moble.main

import android.app.Application
import ci.nsu.moble.main.data.network.TokenManager
import ci.nsu.moble.main.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        // Инициализация TokenManager
        TokenManager.init(this)

        // Инициализация Koin
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(appModule)
        }
    }
}