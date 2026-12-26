package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.ui.theme.GoldBright

/**
 * Interactive 3D perspective tilt container that reacts to drag/touch movement
 * with realistic camera distance, specular sheen highlight, and spring-back physics.
 */
@Composable
fun Tilt3DCard(
    modifier: Modifier = Modifier,
    maxTiltDegrees: Float = 11f,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }
    var glareX by remember { mutableFloatStateOf(0.5f) }
    var glareY by remember { mutableFloatStateOf(0.3f) }
    var isDragging by remember { mutableStateOf(false) }
    var cardSize by remember { mutableStateOf(IntSize.Zero) }

    val rotX by animateFloatAsState(
        targetValue = targetRotX,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "tiltRotX"
    )
    val rotY by animateFloatAsState(
        targetValue = targetRotY,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "tiltRotY"
    )
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.025f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "tiltScale"
    )

    Box(
        modifier = modifier
            .onSizeChanged { cardSize = it }
            .graphicsLayer {
                rotationX = rotX
                rotationY = rotY
                scaleX = scale
                scaleY = scale
                cameraDistance = 12f * density
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        if (cardSize.width > 0 && cardSize.height > 0) {
                            val nx = (offset.x / cardSize.width).coerceIn(0f, 1f)
                            val ny = (offset.y / cardSize.height).coerceIn(0f, 1f)
                            glareX = nx
                            glareY = ny
                            targetRotY = (nx - 0.5f) * 2f * maxTiltDegrees
                            targetRotX = (0.5f - ny) * 2f * maxTiltDegrees
                        }
                    },
                    onDragEnd = {
                        isDragging = false
                        targetRotX = 0f
                        targetRotY = 0f
                        glareX = 0.5f
                        glareY = 0.3f
                    },
                    onDragCancel = {
                        isDragging = false
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDrag = { change, _ ->
                        if (cardSize.width > 0 && cardSize.height > 0) {
                            val nx = (change.position.x / cardSize.width).coerceIn(0f, 1f)
                            val ny = (change.position.y / cardSize.height).coerceIn(0f, 1f)
                            glareX = nx
                            glareY = ny
                            targetRotY = (nx - 0.5f) * 2f * maxTiltDegrees
                            targetRotX = (0.5f - ny) * 2f * maxTiltDegrees
                        }
                    }
                )
            }
            .clickable(onClick = onClick)
            .drawWithContent {
                drawContent()
                if (isDragging || kotlin.math.abs(rotX) > 0.3f || kotlin.math.abs(rotY) > 0.3f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                GoldBright.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.04f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * glareX, size.height * glareY),
                            radius = size.maxDimension * 0.7f
                        )
                    )
                }
            },
        content = content
    )
}
