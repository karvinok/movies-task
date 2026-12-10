package com.karvinok.moviesapp.core.di

import com.karvinok.moviesapp.core.initialization.AppConfig
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(appConfig: AppConfig, config: KoinAppDeclaration? = null): KoinApplication {
    return startKoin {
        config?.invoke(this)
        modules(appModule(appConfig))
    }
}
