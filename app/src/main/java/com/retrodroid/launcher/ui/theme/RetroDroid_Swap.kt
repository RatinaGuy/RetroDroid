
package com.retrodroid.launcher.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun RetroDroidPager(
    homePage: @Composable () -> Unit,
    appsPage: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var dragProgress by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val displayProgress = if (isDragging) {
        dragProgress
    } else {
        progress.value
    }

    val latestProgress = rememberUpdatedState(displayProgress)
    val latestDragging = rememberUpdatedState(isDragging)
    val latestDragProgress = rememberUpdatedState(dragProgress)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        val screenWidth = maxWidth

        val screenWidthPx = with(LocalDensity.current) {
            screenWidth.toPx()
        }

        val edgeWidth = 80.dp //swapper

        // PAGE 1: Metro home
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(
                        x = (-displayProgress * screenWidthPx).roundToInt(),
                        y = 0
                    )
                }
        ) {
            homePage()
        }

        // PAGE 2: Application list
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(
                        x = ((1f - displayProgress) * screenWidthPx)
                            .roundToInt(),
                        y = 0
                    )
                }
        ) {
            appsPage()
        }

        // Edge navigation gesture
        fun Modifier.edgeSwipe(fromRight: Boolean): Modifier {
            return pointerInput(screenWidthPx, fromRight) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        val current = latestProgress.value

                        val allowed = if (fromRight) {
                            current < 0.5f
                        } else {
                            current >= 0.5f
                        }

                        if (allowed) {
                            dragProgress = current
                            isDragging = true

                            scope.launch {
                                progress.stop()
                            }
                        }
                    },

                    onHorizontalDrag = { change, amount ->
                        if (latestDragging.value) {
                            val newProgress =
                                latestDragProgress.value -
                                        amount / screenWidthPx

                            dragProgress = newProgress.coerceIn(0f, 1f)
                            change.consume()
                        }
                    },

                    onDragEnd = {
                        if (latestDragging.value) {
                            val target =
                                if (latestDragProgress.value >= 0.5f) {
                                    1f
                                } else {
                                    0f
                                }

                            scope.launch {
                                progress.snapTo(latestDragProgress.value)
                                isDragging = false

                                progress.animateTo(
                                    targetValue = target,
                                    animationSpec = spring(
                                        dampingRatio = 0.85f,
                                        stiffness = 350f
                                    )
                                )
                            }
                        }
                    },

                    onDragCancel = {
                        if (latestDragging.value) {
                            val target =
                                if (latestDragProgress.value >= 0.5f) {
                                    1f
                                } else {
                                    0f
                                }

                            scope.launch {
                                progress.snapTo(latestDragProgress.value)
                                isDragging = false
                                progress.animateTo(target)
                            }
                        }
                    }
                )
            }
        }

        // Right edge: open application list
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(edgeWidth)
                .fillMaxHeight()
                .edgeSwipe(fromRight = true)
        )

        // Left edge: return to Metro home
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(edgeWidth)
                .fillMaxHeight()
                .edgeSwipe(fromRight = false)
        )
    }
}
