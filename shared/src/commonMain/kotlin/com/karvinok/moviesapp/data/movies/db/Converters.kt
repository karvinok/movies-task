package com.karvinok.moviesapp.data.movies.db

import androidx.room3.ColumnTypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    @ColumnTypeConverter
    fun fromIntList(value: List<Int>): String {
        return Json.encodeToString(value)
    }

    @ColumnTypeConverter
    fun toIntList(value: String): List<Int> {
        return Json.decodeFromString(value)
    }
}