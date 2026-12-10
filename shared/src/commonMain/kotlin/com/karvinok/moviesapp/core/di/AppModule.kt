@file:OptIn(ExperimentalSerializationApi::class)

package com.karvinok.moviesapp.core.di

import com.karvinok.moviesapp.core.database.databaseModule
import com.karvinok.moviesapp.core.initialization.AppConfig
import com.karvinok.moviesapp.core.navigation.navigationModule
import com.karvinok.moviesapp.core.network.networkModule
import com.karvinok.moviesapp.data.movies.moviesDataModule
import com.karvinok.moviesapp.domain.movies.moviesDomainModule
import com.karvinok.moviesapp.presentation.movies.moviesUiModule
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import org.koin.dsl.module

private val configModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
            prettyPrint = true
            isLenient = true
        }
    }

    single<CoroutineDispatcher> { Dispatchers.IO }
}

private val moviesModule = module {
    includes(moviesUiModule)
    includes(moviesDomainModule)
    includes(moviesDataModule)
}

internal fun appModule(config: AppConfig) = module {
    single { config }
    includes(configModule)
    includes(databaseModule)
    includes(networkModule)
    includes(navigationModule)

    includes(moviesModule)
}
