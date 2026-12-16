package com.karvinok.moviesapp

import androidx.compose.ui.window.ComposeUIViewController
import com.karvinok.moviesapp.core.di.initKoin
import com.karvinok.moviesapp.core.initialization.iosAppConfig

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin(iosAppConfig())
    }
) { App() }
