package com.example.engine

import android.opengl.GLSurfaceView
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlin.math.abs

@Composable
fun CosmoGLView(
    simulation: GameSimulation,
    onHudUpdate: (HudSnapshot) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val glView = remember(simulation) {
        val mainHandler = Handler(Looper.getMainLooper())
        var lastX = 0f
        var lastY = 0f
        var downX = 0f
        var downY = 0f
        var downTimeMs = 0L
        var activePointerId = -1
        var movedTooFar = false
        var touchMiningStarted = false

        val holdMineRunnable = Runnable {
            if (activePointerId != -1 && !movedTooFar) {
                touchMiningStarted = true
                simulation.isMiningHeld = true
                simulation.triggerPrimaryAction()
            }
        }

        object : GLSurfaceView(context) {
            init {
                setEGLContextClientVersion(2)
                preserveEGLContextOnPause = true
                setRenderer(CosmoGLRenderer(simulation, onHudUpdate))
                renderMode = RENDERMODE_CONTINUOUSLY
            }

            override fun onTouchEvent(event: MotionEvent): Boolean {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                        val actionIdx = event.actionIndex
                        if (activePointerId == -1) {
                            activePointerId = event.getPointerId(actionIdx)
                            lastX = event.getX(actionIdx)
                            lastY = event.getY(actionIdx)
                            downX = lastX
                            downY = lastY
                            downTimeMs = System.currentTimeMillis()
                            movedTooFar = false
                            touchMiningStarted = false
                            mainHandler.removeCallbacks(holdMineRunnable)
                            mainHandler.postDelayed(holdMineRunnable, 240L)
                        }
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val idx = event.findPointerIndex(activePointerId)
                        if (idx >= 0) {
                            val nx = event.getX(idx)
                            val ny = event.getY(idx)
                            if (abs(nx - downX) > 18f || abs(ny - downY) > 18f) {
                                movedTooFar = true
                                mainHandler.removeCallbacks(holdMineRunnable)
                            }
                            val sens = simulation.profile.lookSensitivity.coerceIn(0.25f, 3.0f)
                            simulation.addLookDelta((nx - lastX) * sens, (ny - lastY) * sens)
                            lastX = nx
                            lastY = ny
                        }
                        return true
                    }
                    MotionEvent.ACTION_POINTER_UP -> {
                        val liftedId = event.getPointerId(event.actionIndex)
                        if (liftedId == activePointerId) {
                            finishTouch()
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        finishTouch()
                        return true
                    }
                }
                return super.onTouchEvent(event)
            }

            private fun finishTouch() {
                mainHandler.removeCallbacks(holdMineRunnable)
                if (touchMiningStarted) {
                    simulation.isMiningHeld = false
                } else if (activePointerId != -1 && !movedTooFar) {
                    val elapsed = System.currentTimeMillis() - downTimeMs
                    if (elapsed < 240L) {
                        simulation.triggerViewportTap()
                    }
                }
                activePointerId = -1
                touchMiningStarted = false
            }
        }
    }

    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        factory = { glView },
        modifier = modifier
    )
}
