package ci.nsu.moble.main.di

import ci.nsu.moble.main.data.local.AppDatabase
import ci.nsu.moble.main.data.repository.AuthRepository
import ci.nsu.moble.main.data.repository.DepositRepository
import ci.nsu.moble.main.ui.viewmodel.DepositViewModel
import ci.nsu.moble.main.ui.viewmodel.HistoryViewModel
import ci.nsu.moble.main.ui.viewmodel.LoginViewModel
import ci.nsu.moble.main.ui.viewmodel.MainViewModel
import ci.nsu.moble.main.ui.viewmodel.RegisterViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // --- База данных ---
    // single = синглтон, создаётся один раз на всё приложение
    single { AppDatabase.getDatabase(androidApplication()) }

    // --- DAO ---
    // get() — Koin сам достанет AppDatabase из контейнера
    single { get<AppDatabase>().depositDao() }

    // --- Репозитории ---
    single { AuthRepository() }
    single { DepositRepository(get()) }

    // --- ViewModels ---
    // factory = новый экземпляр при каждом запросе
    viewModel { LoginViewModel(get()) }
    viewModel { RegisterViewModel(get()) }
    viewModel { MainViewModel(get()) }
    viewModel { DepositViewModel(get(), get()) }
    viewModel { HistoryViewModel(get(), get()) }
}