package com.karvinok.moviesapp.domain.movies

import kotlin.coroutines.cancellation.CancellationException
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.karvinok.moviesapp.data.movies.db.MovieEntity

@OptIn(ExperimentalPagingApi::class)
internal class MoviesRemoteMediator(
    private val moviesRemoteRepository: MoviesRemoteRepository,
    private val moviesLocalRepository: MoviesLocalRepository,
    private val sortBy: String = "popularity.desc"
) : RemoteMediator<Int, MovieEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, MovieEntity>
    ): MediatorResult {
        return try {
            val page = when (loadType) {
                LoadType.REFRESH -> 1
                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                LoadType.APPEND -> {
                    val maxPage = state.pages
                        .flatMap { it.data }
                        .maxOfOrNull { it.page } ?: 0
                    maxPage + 1
                }
            }

            val response = moviesRemoteRepository.getPopularMovies(page, sortBy)
                .getOrElse { error ->
                    if (error is CancellationException) throw error
                    return MediatorResult.Error(error)
                }
            if (loadType == LoadType.REFRESH) {
                moviesLocalRepository.replaceAll(response.results, page)
            } else {
                moviesLocalRepository.insertAll(response.results, page)
            }
            MediatorResult.Success(endOfPaginationReached = !response.hasNextPage)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            MediatorResult.Error(e)
        }
    }
}
