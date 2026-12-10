package com.karvinok.moviesapp.core.initialization

import platform.Foundation.NSBundle

internal fun iosAppConfig() = AppConfig(
    baseUrl = NSBundle.mainBundle.objectForInfoDictionaryKey("BASE_URL") as? String
        ?: "https://api.themoviedb.org/3/",
    apiKey = NSBundle.mainBundle.objectForInfoDictionaryKey("TMDB_API_KEY") as? String ?: "",
    token = NSBundle.mainBundle.objectForInfoDictionaryKey("TMDB_TOKEN") as? String ?: "",
)
