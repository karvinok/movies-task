package com.karvinok.moviesapp

import android.content.Context
import androidx.startup.Initializer
import com.karvinok.moviesapp.core.initialization.AppConfig
import com.karvinok.moviesapp.core.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication

class AppInitializer : Initializer<KoinApplication> {

    override fun create(context: Context): KoinApplication {
        return initKoin(AppConfig(BuildConfig.BASE_URL, BuildConfig.API_KEY, BuildConfig.TOKEN)) {
            androidContext(context)
        }
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> = mutableListOf()
}
