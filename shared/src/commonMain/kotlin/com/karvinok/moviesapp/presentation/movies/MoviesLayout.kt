@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.karvinok.moviesapp.presentation.movies

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.karvinok.moviesapp.core.design.components.BlurHeader
import com.karvinok.moviesapp.core.design.components.LoadingAsyncImage
import com.karvinok.moviesapp.core.design.preview.ValuePP
import com.karvinok.moviesapp.core.design.theme.AppTheme
import com.karvinok.moviesapp.core.design.theme.Theme.colors
import com.karvinok.moviesapp.core.design.theme.Theme.shapes
import com.karvinok.moviesapp.core.design.theme.Theme.spacings
import com.karvinok.moviesapp.core.design.theme.Theme.typography
import com.karvinok.moviesapp.domain.movies.model.Movie
import com.karvinok.moviesapp.presentation.movies.preview.mockMoviesForPreview
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun MoviesLayout(
    state: MoviesState,
    onIntent: (MoviesIntent) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier,
    blurEnabled: Boolean = true,
) {
    val lazyMovies = state.moviesFlow.collectAsLazyPagingItems()
    val hazeState = rememberHazeState()
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeight = with(LocalDensity.current) { headerHeightPx.toDp() }
    val bottomInset = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg01)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .imePadding(),
    ) {
        if (lazyMovies.itemCount > 0) {
            LazyVerticalGrid(
                modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = spacings.s16,
                    end = spacings.s16,
                    top = headerHeight + spacings.s16,
                    bottom = bottomInset + spacings.s16,
                ),
                horizontalArrangement = Arrangement.spacedBy(spacings.s8),
                verticalArrangement = Arrangement.spacedBy(spacings.s8),
            ) {
                items(
                    count = lazyMovies.itemCount,
                    key = lazyMovies.itemKey { it.id },
                ) { index ->
                    lazyMovies[index]?.let { movie ->
                        MovieItem(
                            movie = movie,
                            isFavorited = state.favoriteIds.contains(movie.id),
                            onClick = { onIntent(MoviesIntent.MovieClick(movie)) },
                            onFavoriteClick = { onIntent(MoviesIntent.ToggleFavorite(movie.id)) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }
                }
            }
        }

        if (lazyMovies.loadState.refresh is LoadState.Loading && lazyMovies.itemCount == 0) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = colors.primary,
                strokeWidth = spacings.s2,
            )
        }

        if (lazyMovies.loadState.refresh is LoadState.Error || lazyMovies.loadState.append is LoadState.Error) {
            Button(
                onClick = lazyMovies::retry,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomInset + spacings.s16),
            ) {
                Text("Couldn't load movies. Retry")
            }
        }

        BlurHeader(
            hazeState = hazeState,
            blurEnabled = blurEnabled && lazyMovies.itemCount > 0,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .onSizeChanged { headerHeightPx = it.height },
        ) {
            MoviesHeaderContent(
                state = state,
                onIntent = onIntent,
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
                ),
            )
        }

        AnimatedVisibility(
            visible = lazyMovies.loadState.append is LoadState.Loading,
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(spacings.s2),
                strokeCap = StrokeCap.Square,
                trackColor = colors.secondary.copy(alpha = 0.1f),
                color = colors.primary,
            )
        }
    }
}

@Composable
internal fun MovieItem(
    movie: Movie,
    isFavorited: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = colors.bg01,
                shape = shapes.medium
            )
            .clip(shapes.medium)
            .clickable { onClick() }
            .fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(2f / 3f)
                .run {
                    with(sharedTransitionScope) {
                        sharedElement(
                            sharedContentState = rememberSharedContentState(key = "movie-image-${movie.id}"),
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }
                }
                .clip(shapes.medium)
        ) {
            LoadingAsyncImage(
                url = movie.posterPath,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.bg01),
                photoAlignment = Alignment.TopCenter,
            )

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                colors.bg01.copy(alpha = 0.3f),
                                colors.bg01.copy(alpha = 1f)
                            ),
                            startY = 0f,
                            endY = Float.POSITIVE_INFINITY
                        )
                    )
            )

            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .run {
                        with(sharedTransitionScope) {
                            sharedElement(
                                sharedContentState = rememberSharedContentState(key = "movie-fav-icon-${movie.id}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                        }
                    }
            ) {
                Icon(
                    imageVector = if (isFavorited) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorited) "Remove from favorites" else "Add to favorites",
                    tint = colors.onImage,
                    modifier = Modifier.size(spacings.s20)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(spacings.s8)
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Text(
                text = movie.title,
                color = colors.text01,
                style = typography.body01Highlight,
                maxLines = 2,
                modifier = Modifier.run {
                    with(sharedTransitionScope) {
                        sharedBounds(
                            sharedContentState = rememberSharedContentState(key = "movie-title-${movie.id}"),
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                    }
                }
            )
        }
    }
}

@Preview
@Composable
private fun MoviesLayoutPreview(
    @PreviewParameter(ValuePP::class, 2) value: Int
) {
    val moviesFlow = flowOf(PagingData.from(mockMoviesForPreview))

    AppTheme {
        SharedTransitionLayout {
            AnimatedVisibility(true) {
                MoviesLayout(
                    state = MoviesState(
                        moviesFlow = moviesFlow,
                        currentMode = if (value == 0) MoviesMode.POPULAR else MoviesMode.SEARCH,
                        favoriteIds = setOf(1)
                    ),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedVisibility,
                    blurEnabled = false,
                    onIntent = {}
                )
            }
        }
    }
}
