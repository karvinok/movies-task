package com.karvinok.moviesapp.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.karvinok.moviesapp.data.movies.db.FavoritedMovieDao
import com.karvinok.moviesapp.data.movies.db.FavoritedMovieEntity
import com.karvinok.moviesapp.data.movies.db.MovieDao
import com.karvinok.moviesapp.data.movies.db.MovieEntity

@Database(
    entities = [
        MovieEntity::class,
        FavoritedMovieEntity::class,
    ],
    version = 3,
    exportSchema = false
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun favoritedMovieDao(): FavoritedMovieDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
