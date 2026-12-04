package nith.daily.videoplayerapp.di

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import nith.daily.videoplayerapp.data.impl.FavoritesRepositoryImpl
import nith.daily.videoplayerapp.data.impl.HomeRepositoryImpl
import nith.daily.videoplayerapp.data.impl.PlaybackRepositoryImpl
import nith.daily.videoplayerapp.data.impl.RailsApi
import nith.daily.videoplayerapp.data.local.db.AppDatabase
import nith.daily.videoplayerapp.data.local.db.FavouriteDao
import nith.daily.videoplayerapp.data.local.pref.PlaybackPrefs
import nith.daily.videoplayerapp.data.repository.FavoritesRepository
import nith.daily.videoplayerapp.data.repository.HomeRepository
import nith.daily.videoplayerapp.data.repository.PlaybackRepository
import nith.daily.videoplayerapp.data.usecase.GetHomeCarouselsUseCase
import nith.daily.videoplayerapp.data.usecase.ObserveFavoritesUseCase
import nith.daily.videoplayerapp.data.usecase.ObserveResumePositionsUseCase
import nith.daily.videoplayerapp.data.usecase.ToggleFavoriteUseCase
import nith.daily.videoplayerapp.ui.home.HomeViewModel
import nith.daily.videoplayerapp.ui.player.PlayerViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

expect val platformModule: Module

val viewModelModule = module {
    factoryOf(::HomeViewModel)
    factoryOf(::PlayerViewModel)
}

val repositoryModule = module {
    single<HomeRepository> {
        HomeRepositoryImpl(get(), get())
    }
    single<FavoritesRepository> {
        FavoritesRepositoryImpl(get())
    }

    single<PlaybackRepository> {
        PlaybackRepositoryImpl(get())
    }
    single<FavouriteDao> {
        get<AppDatabase>().favouriteDao()
    }
    single {
        PlaybackPrefs(get())
    }
    single<Json> {
        Json {
            ignoreUnknownKeys = true
        }
    }
    single {
        HttpClient()
    }
    single {
        RailsApi(get())
    }
}

val useCaseModule = module {
    factoryOf(::GetHomeCarouselsUseCase)
    factoryOf(::ObserveFavoritesUseCase)
    factoryOf(::ObserveResumePositionsUseCase)
    factoryOf(::ToggleFavoriteUseCase)
}

val dataModule = module {
    single {
        val json = Json { ignoreUnknownKeys = true }
        HttpClient {
            install(ContentNegotiation) {
                json(json, contentType = ContentType.Any)
            }
        }
    }
}

fun initKoin(appDeclaration: (KoinApplication.() -> Unit) = {}) = startKoin {
    appDeclaration()
    modules(
        platformModule,
        viewModelModule,
        dataModule,
        useCaseModule,
        repositoryModule
    )
}
