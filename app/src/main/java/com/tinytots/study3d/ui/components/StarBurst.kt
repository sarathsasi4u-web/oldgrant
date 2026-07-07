package com.tinytots.study3d.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * A big bouncy star that pops in, holds briefly, then fades - the app's universal
 * "you did it!" reward, shown after every correct tap.
 */
@Composable
fun StarBurst(visible: Boolean, modifier: Modifier = Modifier, onFinished: () -> Unit = {}) {
    if (!visible) return

    var targetScale by remember { mutableFloatStateOf(0f) }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "starScale"
    )

    LaunchedEffect(visible) {
        targetScale = 1f
        delay(750)
        targetScale = 0f
        delay(200)
        onFinished()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "⭐",
            fontSize = 120.sp,
            modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
        )
    }
}
