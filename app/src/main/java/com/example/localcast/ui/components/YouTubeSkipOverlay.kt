package com.example.localcast.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Authentic YouTube-Style Curved Arc Shape:
 * Anchored to the edge (right or left) and curves smoothly inward towards the screen center.
 */
class YouTubeArcShape(private val isForward: Boolean) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            val w = size.width
            val h = size.height
            if (isForward) {
                // Anchored to the right screen edge, dome curves inward to the left
                moveTo(w, 0f)
                lineTo(w, h)
                lineTo(w * 0.28f, h)
                quadraticTo(0f, h * 0.5f, w * 0.28f, 0f)
                close()
            } else {
                // Anchored to the left screen edge, dome curves inward to the right
                moveTo(0f, 0f)
                lineTo(0f, h)
                lineTo(w * 0.72f, h)
                quadraticTo(w, h * 0.5f, w * 0.72f, 0f)
                close()
            }
        }
        return Outline.Generic(path)
    }
}

/**
 * YouTube-style Animated Skip Overlay:
 * Features:
 * 1. Signature curved semi-oval / arc backdrop anchored on the side.
 * 2. Cascading triple arrowheads (>>> or <<<) pulsing sequentially in wave motion.
 * 3. Tactile bouncing text with spring pop on every consecutive tap/press (+10s, +20s, +30s...).
 * 4. Expanding ripple splash effect.
 */
@Composable
fun YouTubeSkipRippleOverlay(
    visible: Boolean,
    isForward: Boolean,
    accumulatedSeconds: Int,
    triggerCount: Int = 0,
    modifier: Modifier = Modifier
) {
    // Spring pop scale animation for the seconds text whenever user skips consecutively
    val textScale = remember { Animatable(1f) }
    val rippleScale = remember { Animatable(0.2f) }
    val rippleAlpha = remember { Animatable(0.6f) }

    LaunchedEffect(accumulatedSeconds, triggerCount) {
        if (visible && accumulatedSeconds > 0) {
            // Instant lively spring bounce
            textScale.snapTo(1.32f)
            textScale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(triggerCount) {
        if (visible && triggerCount > 0) {
            // Ripple wave expansion on each tap
            rippleScale.snapTo(0.25f)
            rippleAlpha.snapTo(0.55f)
            rippleScale.animateTo(
                targetValue = 1.35f,
                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
            )
            rippleAlpha.animateTo(
                targetValue = 0.0f,
                animationSpec = tween(durationMillis = 450, easing = LinearEasing)
            )
        }
    }

    // Continuous flowing wave animation for the 3 chevrons (>>> or <<<)
    val infiniteTransition = rememberInfiniteTransition(label = "youtube_chevrons")
    val chevronProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "chevron_wave"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(120)) + slideInHorizontally(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            initialOffsetX = { fullWidth -> if (isForward) fullWidth / 2 else -fullWidth / 2 }
        ),
        exit = fadeOut(animationSpec = tween(180)) + slideOutHorizontally(
            animationSpec = tween(220, easing = FastOutSlowInEasing),
            targetOffsetX = { fullWidth -> if (isForward) fullWidth / 3 else -fullWidth / 3 }
        ),
        modifier = modifier
    ) {
        val arcShape = remember(isForward) { YouTubeArcShape(isForward) }

        Box(
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight(0.62f)
                .clip(arcShape)
                .background(
                    Brush.horizontalGradient(
                        colors = if (isForward) {
                            listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        } else {
                            listOf(
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.35f)
                            )
                        }
                    )
                )
                .testTag("youtube_skip_overlay_${if (isForward) "forward" else "rewind"}"),
            contentAlignment = if (isForward) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            // Expanding ripple wave splash inside the arc
            Canvas(modifier = Modifier.matchParentSize()) {
                val centerOffset = Offset(
                    x = if (isForward) size.width * 0.65f else size.width * 0.35f,
                    y = size.height * 0.5f
                )
                val baseRadius = size.width * 0.45f
                if (rippleAlpha.value > 0.01f) {
                    drawCircle(
                        color = Color.White.copy(alpha = rippleAlpha.value * 0.25f),
                        radius = baseRadius * rippleScale.value,
                        center = centerOffset,
                        style = Fill
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = rippleAlpha.value * 0.45f),
                        radius = baseRadius * rippleScale.value,
                        center = centerOffset,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            // Foreground Content: Cascading Triangles + Bouncing Seconds Text
            Column(
                modifier = Modifier
                    .padding(
                        start = if (isForward) 28.dp else 40.dp,
                        end = if (isForward) 40.dp else 28.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Triple Animated Chevrons
                YouTubeChevronsRow(
                    isForward = isForward,
                    progress = chevronProgress
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Bouncing Accumulated Seconds Text
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.scale(textScale.value)
                ) {
                    Text(
                        text = "${if (isForward) "+" else "-"}${accumulatedSeconds}s",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (accumulatedSeconds <= 10) "10 seconds" else "$accumulatedSeconds seconds",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

/**
 * 3 Animated Chevrons flowing sequentially in wave motion, exactly like YouTube.
 */
@Composable
private fun YouTubeChevronsRow(
    isForward: Boolean,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val arrowIndices = if (isForward) listOf(0, 1, 2) else listOf(2, 1, 0)
        for (i in arrowIndices) {
            // Phase offset for each arrow to create the rolling light wave
            val phaseOffset = i * 0.28f
            val localProgress = ((progress + phaseOffset) % 1.0f)
            // Pulse alpha and slight horizontal offset
            val alpha = when {
                localProgress < 0.45f -> 0.35f + (localProgress / 0.45f) * 0.65f // fades in to 1.0f
                localProgress < 0.80f -> 1.0f - ((localProgress - 0.45f) / 0.35f) * 0.65f // fades out to 0.35f
                else -> 0.35f
            }
            val offsetShift = if (isForward) {
                if (localProgress in 0.2f..0.6f) 3.dp else 0.dp
            } else {
                if (localProgress in 0.2f..0.6f) (-3).dp else 0.dp
            }

            YouTubeArrowTriangle(
                isForward = isForward,
                alpha = alpha,
                modifier = Modifier
                    .padding(horizontal = 1.dp)
                    .width(16.dp)
                    .height(20.dp)
            )
        }
    }
}

/**
 * Crisp Canvas Triangle Arrowhead (pointing right for forward, left for rewind).
 */
@Composable
private fun YouTubeArrowTriangle(
    isForward: Boolean,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            if (isForward) {
                // Pointing Right
                moveTo(0f, 0f)
                lineTo(w, h * 0.5f)
                lineTo(0f, h)
                close()
            } else {
                // Pointing Left
                moveTo(w, 0f)
                lineTo(0f, h * 0.5f)
                lineTo(w, h)
                close()
            }
        }
        drawPath(
            path = path,
            color = Color.White.copy(alpha = alpha.coerceIn(0.2f, 1.0f)),
            style = Fill
        )
    }
}
