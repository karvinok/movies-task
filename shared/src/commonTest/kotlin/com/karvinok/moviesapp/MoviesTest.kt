@file:OptIn(ExperimentalPagingApi::class)

package com.karvinok.moviesapp

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.MediatorResult
import com.karvinok.moviesapp.data.movies.db.MovieEntity
import com.karvinok.moviesapp.domain.movies.MoviesLocalRepository
import com.karvinok.moviesapp.domain.movies.MoviesRemoteMediator
import com.karvinok.moviesapp.domain.movies.MoviesRemoteRepository
import com.karvinok.moviesapp.domain.movies.SearchMoviesPagingSource
import com.karvinok.moviesapp.domain.movies.model.Movie
import com.karvinok.moviesapp.domain.movies.model.MoviesPage
import com.karvinok.moviesapp.presentation.movies.MoviesMode
import com.karvinok.moviesapp.presentation.movies.MoviesState
import com.karvinok.moviesapp.presentation.movies.movieQueries
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame

class MoviesTest {
    private val movie = Movie(1, "Batman", null, 1.0)
    private val page = MoviesPage(1, listOf(movie), 1, 1)

    @Test
    fun popularCancelsPendingSearchAndClearingImmediatelyResetsResults() = runTest {
        val popular = MoviesState()
        val search = popular.copy(currentMode = MoviesMode.SEARCH)
        val queries = flow {
            emit(popular)
            emit(search)
            emit(search.copy(searchQuery = "Bat"))
            delay(100)
            emit(popular)
            delay(400)
            emit(search.copy(searchQuery = "Batman"))
            delay(400)
            emit(search)
        }.movieQueries().toList()

        assertEquals(listOf(null, "", null, "Batman", ""), queries)
    }

    @Test
    fun lastSearchPageStopsPaging() = runTest {
        val source = SearchMoviesPagingSource(Remote(Result.success(page)), "Batman")
        val result = source.load(PagingSource.LoadParams.Refresh(null, 20, false))
        assertNull(assertIs<PagingSource.LoadResult.Page<Int, Movie>>(result).nextKey)
    }

    @Test
    fun failedRefreshKeepsCachedMoviesAndReportsError() = runTest {
        val failure = Throwable("Offline")
        val cache = Cache(listOf(movie))
        val mediator = MoviesRemoteMediator(Remote(Result.failure(failure)), cache)
        val result = mediator.load(LoadType.REFRESH, emptyState())
        assertSame(failure, assertIs<MediatorResult.Error>(result).throwable)
        assertEquals(listOf(movie), cache.movies)
    }

    @Test
    fun successfulRefreshReplacesCache() = runTest {
        val cache = Cache(listOf(movie.copy(id = 2)))
        val mediator = MoviesRemoteMediator(Remote(Result.success(page)), cache)
        val result = mediator.load(LoadType.REFRESH, emptyState())
        assertIs<MediatorResult.Success>(result)
        assertEquals(listOf(movie), cache.movies)
    }

    private fun emptyState() = PagingState<Int, MovieEntity>(emptyList(), null, PagingConfig(20), 0)

    private class Remote(val response: Result<MoviesPage>) : MoviesRemoteRepository {
        override suspend fun getPopularMovies(page: Int, sortBy: String) = response
        override suspend fun searchMovies(query: String, page: Int) = response
        override suspend fun getMovieDetails(movieId: Int) = error("Unexpected details request")
    }

    private class Cache(var movies: List<Movie>) : MoviesLocalRepository {
        override suspend fun replaceAll(movies: List<Movie>, page: Int) {
            this.movies = movies
        }

        override suspend fun insertAll(movies: List<Movie>, page: Int) { this.movies += movies }
        override suspend fun insert(movie: Movie, page: Int) = error("Unexpected insert")
        override fun providePagingSource() = error("Unexpected paging source")
        override suspend fun addFavorite(movieId: Int) = error("Unexpected favorite")
        override suspend fun removeFavorite(movieId: Int) = error("Unexpected removal")
        override suspend fun isFavorited(movieId: Int) = error("Unexpected favorite lookup")
        override suspend fun getAllFavoritedMovieIds() = error("Unexpected favorites lookup")
        override fun getFavoritesFlow() = error("Unexpected favorites subscription")
    }
}
