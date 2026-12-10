@file:OptIn(ExperimentalTime::class)

package com.karvinok.moviesapp.data.movies.db

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Entity(tableName = "favorited_movies")
data class FavoritedMovieEntity(
    @PrimaryKey
    val movieId: Int,
    val addedAt: Long = Clock.System.now().epochSeconds
)
