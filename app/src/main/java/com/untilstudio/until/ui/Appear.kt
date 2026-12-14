package com.untilstudio.until.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** The one entrance motion used across the app: a short, quiet rise. */
@Composable
fun Appear(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    distanceDp: Int = 6,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    val reduceMotion = !android.animation.ValueAnimator.areAnimatorsEnabled()
    LaunchedEffect(Unit) {
        if (!reduceMotion && delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else 320,
            easing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f),
            delayMillis = 0,
        ),
        label = "appear",
    )
    Box(
        modifier
            .alpha(progress)
            .graphicsLayer { translationY = (1f - progress) * distanceDp.dp.toPx() }
    ) {
        content()
    }
}
