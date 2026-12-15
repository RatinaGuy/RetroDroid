
package com.retrodroid.launcher.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.launch

@Composable
fun RetroDroidPagr(
    homePage: @Composable () -> Unit,
    appsPage: @Composable () -> Unit
) {
    val animatedProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var dragProgress by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val progress = if (isDragging) {
        dragProgress
    } else {
        animatedProgress.value
    }

// Keep gesture detectors updated with the latest values
    val latestProgress = rememberUpdatedState(progress)
    val latestIsDragging = rememberUpdatedState(isDragging)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        val pageWidth = maxWidth

        val pageWidthPx = with(LocalDensity.current) {
            pageWidth.toPx()
        }

        val edgeWidth = 32.dp

        // Both pages move together
        Row(
            modifier = Modifier
                .width(pageWidth * 2)
                .fillMaxHeight()
                .graphicsLayer {
                    translationX = -progress * pageWidthPx
                }
        ) {
            Box(
                modifier = Modifier
                    .width(pageWidth)
                    .fillMaxHeight()
            ) {
                homePage()
            }

            Box(
                modifier = Modifier
                    .width(pageWidth)
                    .fillMaxHeight()
            ) {
                appsPage()
            }
        }

        // Gesture detector for the two narrow screen edges
        fun Modifier.edgeSwipe(fromRight: Boolean): Modifier {
            return pointerInput(pageWidthPx, fromRight) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        val currentProgress = latestProgress.value

                        val allowed = if (fromRight) {
                            currentProgress < 0.5f
                        } else {
                            currentProgress >= 0.5f
                        }

                        if (allowed) {
                            dragProgress = currentProgress
                            isDragging = true
                            scope.launch {
                                animatedProgress.stop()
                            }
                        }
                    },

                    onHorizontalDrag = { change, dragAmount ->
                        if (latestIsDragging.value) {
                            dragProgress = (
                                    dragProgress - dragAmount / pageWidthPx
                                    ).coerceIn(0f, 1f)

                            change.consume()
                        }
                    },

                    onDragEnd = {
                        if (latestIsDragging.value) {
                            val target = if (dragProgress >= 0.5f) {
                                1f
                            } else {
                                0f
                            }

                            scope.launch {
                                animatedProgress.snapTo(dragProgress)
                                isDragging = false

                                animatedProgress.animateTo(
                                    targetValue = target,
                                    animationSpec = spring(
                                        dampingRatio = 0.85f,
                                        stiffness = 400f
                                    )
                                )
                            }
                        }
                    },

                    onDragCancel = {
                        if (latestIsDragging.value) {
                            val target = if (dragProgress >= 0.5f) {
                                1f
                            } else {
                                0f
                            }

                            scope.launch {
                                animatedProgress.snapTo(dragProgress)
                                isDragging = false
                                animatedProgress.animateTo(target)
                            }
                        }
                    }
                )
            }
        }

        // RIGHT EDGE: Open application list
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(edgeWidth)
                .fillMaxHeight()
                .edgeSwipe(fromRight = true)
        )

        // LEFT EDGE: Return to Metro home
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(edgeWidth)
                .fillMaxHeight()
                .edgeSwipe(fromRight = false)
        )
    }
}
