package com.karvinok.moviesapp.core.initialization

/** Platform hosts supply configuration before starting shared dependency injection. */
class AppConfig(
    val baseUrl: String,
    val apiKey: String,
    val token: String,
)
