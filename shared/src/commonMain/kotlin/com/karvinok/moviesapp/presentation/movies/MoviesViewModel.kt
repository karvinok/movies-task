package com.karvinok.moviesapp.presentation.movies

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.karvinok.moviesapp.core.base.StateEventViewModel
import com.karvinok.moviesapp.core.base.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest

internal class MoviesViewModel(
    private val router: MoviesRouter,
    private val interactor: MoviesInteractor
) : StateEventViewModel<MoviesState, MoviesEvent, MoviesIntent>(MoviesState()) {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val movies = state.movieQueries()
        .flatMapLatest { query ->
            when {
                query == null -> interactor.subscribeToMovies()
                query.isBlank() -> flowOf(PagingData.empty())
                else -> interactor.searchMovies(query)
            }
        }
        .cachedIn(viewModelScope)

    init {
        mutateState { copy(moviesFlow = movies) }
        launch {
            interactor.getFavoritesFlow().collect { ids ->
                mutateState { copy(favoriteIds = ids) }
            }
        }
    }

    override fun consumeIntent(intent: MoviesIntent) {
        when (intent) {
            MoviesIntent.BackClick -> router.navigateBack()
            is MoviesIntent.MovieClick -> router.navigateToMovieDetails(intent.movie)
            is MoviesIntent.ToggleFavorite -> launch {
                runCatching { interactor.toggleFavorite(intent.movieId) }
            }
            is MoviesIntent.SwitchMode -> mutateState { copy(currentMode = intent.mode) }
            is MoviesIntent.SearchQueryChanged -> mutateState { copy(searchQuery = intent.query) }
        }
    }
}

// null selects Popular. An empty query clears Search immediately.
@OptIn(ExperimentalCoroutinesApi::class)
internal fun Flow<MoviesState>.movieQueries(): Flow<String?> =
    map { state -> state.searchQuery.takeIf { state.currentMode == MoviesMode.SEARCH } }
        .distinctUntilChanged()
        .transformLatest { query ->
            if (!query.isNullOrBlank()) delay(300)
            emit(query)
        }
        .distinctUntilChanged()
