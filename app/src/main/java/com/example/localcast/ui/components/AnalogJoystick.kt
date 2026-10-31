package com.example.localcast.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun AnalogJoystick(
    scale: Float,
    alpha: Float,
    onMove: (x: Float, y: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val outerSize: Dp = (110.dp * scale)
    val thumbSize: Dp = (50.dp * scale)

    val density = LocalDensity.current
    val maxRadiusPx = with(density) { ((outerSize - thumbSize) / 2).toPx() }

    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .size(outerSize)
            .testTag("psp_analog_joystick")
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color(0xFF1E2838).copy(alpha = alpha),
                        Color(0xFF0F1520).copy(alpha = alpha),
                        Color(0xFF070A10).copy(alpha = alpha)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.radialGradient(
                    listOf(CyanAccent.copy(alpha = 0.5f), DarkBorder)
                ),
                shape = CircleShape
            )
            .pointerInput(scale) {
                detectDragGestures(
                    onDragStart = { },
                    onDragEnd = {
                        offsetX = 0f
                        offsetY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        offsetX = 0f
                        offsetY = 0f
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val newX = offsetX + dragAmount.x
                        val newY = offsetY + dragAmount.y
                        val distance = sqrt(newX * newX + newY * newY)

                        if (distance <= maxRadiusPx) {
                            offsetX = newX
                            offsetY = newY
                        } else {
                            val angle = atan2(newY, newX)
                            offsetX = cos(angle) * maxRadiusPx
                            offsetY = sin(angle) * maxRadiusPx
                        }

                        val normalizedX = if (maxRadiusPx > 0) (offsetX / maxRadiusPx).coerceIn(-1f, 1f) else 0f
                        val normalizedY = if (maxRadiusPx > 0) (offsetY / maxRadiusPx).coerceIn(-1f, 1f) else 0f
                        onMove(normalizedX, normalizedY)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(outerSize * 0.8f)) {
            val center = Offset(size.width / 2, size.height / 2)
            drawCircle(
                color = Color(0xFF263346).copy(alpha = alpha * 0.4f),
                radius = size.minDimension / 2,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF263346).copy(alpha = alpha * 0.3f),
                radius = size.minDimension / 3,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .size(thumbSize)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF3B4860).copy(alpha = alpha),
                            Color(0xFF202A3C).copy(alpha = alpha),
                            Color(0xFF111724).copy(alpha = alpha)
                        )
                    )
                )
                .border(1.dp, CyanAccent.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(thumbSize * 0.45f)
                    .clip(CircleShape)
                    .background(Color(0xFF0F1520).copy(alpha = alpha))
                    .border(0.5.dp, Color(0xFF3B4860), CircleShape)
            )
        }
    }
}
