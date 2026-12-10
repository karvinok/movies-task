package com.karvinok.moviesapp.core.design.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect

/** Shared header preset; callers can customize it with HazeBlurStyle.then. */
@Composable
fun headerBlurStyle(): HazeBlurStyle {
    val background = Theme.colors.bg01
    return remember(background) {
        HazeBlurStyle {
            blurRadius(24.dp)
            noiseFactor(0.02f)
            backgroundColor(background)
            colorEffects(listOf(HazeColorEffect.tint(background.copy(alpha = 0.55f))))
            fallbackColorEffect(HazeColorEffect.tint(background.copy(alpha = 0.96f)))
        }
    }
}
