package com.karvinok.moviesapp.core.design.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import com.karvinok.moviesapp.core.design.theme.headerBlurStyle
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceRetention
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Blurs a caller-owned source behind sharp header content.
 *
 * Place above content marked with hazeSource using the same screen-local state.
 * The caller owns system insets and the scrolling content's top padding.
 */
@Composable
fun BlurHeader(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    style: HazeBlurStyle = headerBlurStyle(),
    blurEnabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val resolvedStyle = remember(style, blurEnabled) {
        // Leaving the enabled style untouched preserves Haze's platform defaults.
        if (blurEnabled) style else style.then { blurEnabled(false) }
    }
    Box(
        modifier = modifier
            .clipToBounds()
            .hazeBlur(
                input = HazeInput.Sources(
                    state = hazeState,
                    retention = HazeSourceRetention.ClearWhenUnavailable,
                ),
                style = resolvedStyle,
            ),
        content = content,
    )
}
