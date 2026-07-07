package com.tinytots.study3d.gl

import android.content.Context
import android.graphics.PixelFormat
import android.opengl.GLSurfaceView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

private fun opaqueGlView(context: Context, renderer: BaseToonRenderer): GLSurfaceView =
    GLSurfaceView(context).apply {
        setEGLContextClientVersion(2)
        setRenderer(renderer)
    }

private fun transparentGlView(context: Context, renderer: BaseToonRenderer): GLSurfaceView =
    GLSurfaceView(context).apply {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        holder.setFormat(PixelFormat.TRANSLUCENT)
        setZOrderOnTop(true)
        setRenderer(renderer)
    }

/** Wires a [GLSurfaceView]'s onPause/onResume to the Compose lifecycle so the render thread doesn't spin in the background. */
@Composable
private fun rememberLifecycleAwareGlView(
    transparent: Boolean,
    renderer: BaseToonRenderer
): GLSurfaceView {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val glView = remember {
        if (transparent) transparentGlView(context, renderer) else opaqueGlView(context, renderer)
    }
    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return glView
}

/** A single rotating, cel-shaded 3D shape used by the Shapes lesson. Tap to cycle its color. */
@Composable
fun ShapeScene3D(state: ShapeSceneState, modifier: Modifier = Modifier, onTap: (() -> Unit)? = null) {
    val renderer = remember(state) { ShapeToonRenderer(state) }
    val glView = rememberLifecycleAwareGlView(transparent = false, renderer = renderer)
    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { glView },
            update = { view ->
                view.setOnTouchListener { _, event ->
                    if (onTap != null && event.action == android.view.MotionEvent.ACTION_UP) onTap()
                    true
                }
            }
        )
    }
}

/** The bouncing cartoon robot mascot, rendered with a transparent background so it floats over the UI. */
@Composable
fun MascotScene3D(modifier: Modifier = Modifier) {
    val renderer = remember { MascotToonRenderer() }
    val glView = rememberLifecycleAwareGlView(transparent = true, renderer = renderer)
    AndroidView(modifier = modifier, factory = { glView })
}
