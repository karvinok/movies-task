package com.karvinok.moviesapp.presentation.movies

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.karvinok.moviesapp.core.design.theme.Theme.colors
import com.karvinok.moviesapp.core.design.theme.Theme.shapes
import com.karvinok.moviesapp.core.design.theme.Theme.spacings
import com.karvinok.moviesapp.core.design.theme.Theme.typography

@Composable
internal fun MoviesHeaderContent(
    state: MoviesState,
    onIntent: (MoviesIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacings.s16, vertical = spacings.s8),
            horizontalArrangement = Arrangement.spacedBy(spacings.s8)
        ) {
            Button(
                onClick = { onIntent(MoviesIntent.SwitchMode(MoviesMode.POPULAR)) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = colors.text01
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Popular",
                    style = typography.body01Highlight
                )
            }

            Button(
                onClick = { onIntent(MoviesIntent.SwitchMode(MoviesMode.SEARCH)) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = colors.text01
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Search",
                    style = typography.body01Highlight
                )
            }
        }

        AnimatedVisibility(
            visible = state.currentMode == MoviesMode.SEARCH,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { onIntent(MoviesIntent.SearchQueryChanged(it)) },
                shape = shapes.medium,
                placeholder = {
                    Text("Search movies...", color = colors.text01)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacings.s16, vertical = spacings.s8),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = colors.text01,
                    unfocusedTextColor = colors.text01,
                    focusedIndicatorColor = colors.primary,
                    unfocusedIndicatorColor = colors.secondary
                ),
                singleLine = true
            )
        }
    }
}
