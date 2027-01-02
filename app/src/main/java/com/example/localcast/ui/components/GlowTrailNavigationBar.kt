package com.example.localcast.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppElevation
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch
import kotlin.math.abs

data class GlowNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

/**
 * Mobile bottom navigation bar featuring a GPU-accelerated "Glow Trail" comet streak:
 * whenever the selected tab changes, a bright cyan-to-white comet streaks along the top edge
 * to the new tab, leaving a fading tail of light, a soft downward wash, and a gliding pill.
 */
@Composable
fun GlowTrailNavigationBar(
    tabs: List<GlowNavTab>,
    selectedIndex: Int,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, tabs.lastIndex)

    // Comet head & tail positions in normalized tab index space (0..tabs.lastIndex)
    val headPos = remember { Animatable(clampedIndex.toFloat()) }
    val tailPos = remember { Animatable(clampedIndex.toFloat()) }
    val pillPos = remember { Animatable(clampedIndex.toFloat()) }
    val streakIntensity = remember { Animatable(0f) }
    val arrivalFlare = remember { Animatable(0f) }
    var lastObservedIndex by remember { mutableIntStateOf(clampedIndex) }

    LaunchedEffect(clampedIndex) {
        if (clampedIndex == lastObservedIndex) return@LaunchedEffect
        val target = clampedIndex.toFloat()
        val distance = abs(target - lastObservedIndex).coerceAtLeast(1f)
        lastObservedIndex = clampedIndex

        // Scale duration subtly with travel distance so 1-tab hops feel snappy and 3-tab hops feel dramatic
        val headDuration = (280 + (distance * 65f).toInt()).coerceAtMost(475)
        val tailDuration = (440 + (distance * 95f).toInt()).coerceAtMost(700)

        launch {
            streakIntensity.snapTo(1f)
            streakIntensity.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = tailDuration + 160, easing = FastOutSlowInEasing)
            )
        }
        launch {
            headPos.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = headDuration,
                    easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                )
            )
            // Soft arrival flare pulse when the comet touches down at the destination tab
            arrivalFlare.snapTo(1f)
            arrivalFlare.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
        launch {
            tailPos.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = tailDuration,
                    easing = CubicBezierEasing(0.42f, 0f, 0.22f, 1f)
                )
            )
        }
        launch {
            pillPos.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Surface(
        color = DarkSurface,
        tonalElevation = AppElevation.high,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(74.dp)
        ) {
            // Subtle top divider border behind the luminous comet rail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(BorderSubtle)
            )

            // Back-layer Canvas: gliding active blue pill + soft ambient arrival wash
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val count = tabs.size
                val slotW = size.width / count
                val isRtl = layoutDirection == LayoutDirection.Rtl

                fun centerXFor(pos: Float): Float =
                    if (isRtl) size.width - (pos + 0.5f) * slotW else (pos + 0.5f) * slotW

                val pillW = 64.dp.toPx().coerceAtMost(slotW - 12.dp.toPx())
                val pillH = 32.dp.toPx()
                val pillCenterX = centerXFor(pillPos.value)
                val pillTopY = 12.dp.toPx()
                val pillCenterY = pillTopY + pillH * 0.5f
                val flash = streakIntensity.value
                val flare = arrivalFlare.value

                // Soft cyan light spill under the comet as it streaks across the bar
                val headX = centerXFor(headPos.value)
                if (flash > 0.01f) {
                    val washR = 52.dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BrandPrimary.copy(alpha = 0.18f * flash),
                                BrandPrimary.copy(alpha = 0.06f * flash),
                                Color.Transparent
                            ),
                            center = Offset(headX, 2.dp.toPx()),
                            radius = washR
                        ),
                        radius = washR,
                        center = Offset(headX, 2.dp.toPx())
                    )
                }

                // Arrival glow halo around the active pill on touchdown
                if (flare > 0.01f) {
                    val flareR = 44.dp.toPx() * (0.9f + 0.25f * (1f - flare))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BrandPrimary.copy(alpha = 0.34f * flare),
                                BrandPrimary.copy(alpha = 0.09f * flare),
                                Color.Transparent
                            ),
                            center = Offset(pillCenterX, pillCenterY),
                            radius = flareR
                        ),
                        radius = flareR,
                        center = Offset(pillCenterX, pillCenterY)
                    )
                }

                // Gliding active tab pill (matches existing ElectricBlue / BrandSecondary pill)
                drawRoundRect(
                    color = BrandSecondary,
                    topLeft = Offset(pillCenterX - pillW * 0.5f, pillTopY),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f)
                )

                // Subtle glowing cyan rim tint on the pill while streaking or landing
                val rimAlpha = (flash * 0.45f + flare * 0.55f).coerceIn(0f, 0.7f)
                if (rimAlpha > 0.01f) {
                    drawRoundRect(
                        color = BrandPrimary.copy(alpha = rimAlpha),
                        topLeft = Offset(pillCenterX - pillW * 0.5f, pillTopY),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx())
                    )
                }
            }

            // Tab items row (icons + labels with >= 48.dp touch targets and crisp ripple)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == clampedIndex
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) BrandPrimary else TextMuted,
                        animationSpec = tween(durationMillis = 200),
                        label = "glow_nav_label"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) Color.White else TextMuted,
                        animationSpec = tween(durationMillis = 200),
                        label = "glow_nav_icon"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "glow_nav_scale"
                    )

                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                selected = isSelected
                                role = Role.Tab
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = false, radius = 38.dp, color = BrandPrimary),
                                onClick = tab.onClick
                            )
                            .testTag(tab.testTag)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(64.dp)
                                .height(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Front-layer Canvas: Glowing comet streak + fading tail of light along the top rail
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .align(Alignment.TopCenter)
            ) {
                val count = tabs.size
                val slotW = size.width / count
                val isRtl = layoutDirection == LayoutDirection.Rtl
                val trackY = 2.dp.toPx()

                fun centerXFor(pos: Float): Float =
                    if (isRtl) size.width - (pos + 0.5f) * slotW else (pos + 0.5f) * slotW

                val headX = centerXFor(headPos.value)
                val tailX = centerXFor(tailPos.value)
                val flash = streakIntensity.value
                val flare = arrivalFlare.value
                val activeCenterX = centerXFor(pillPos.value)

                // Subtle calm resting light bar above the active tab so it stays anchored when idle
                val idleHalfW = 15.dp.toPx()
                val idleAlpha = (1f - flash * 0.6f).coerceIn(0.25f, 1f)
                drawLine(
                    color = BrandPrimary.copy(alpha = 0.24f * idleAlpha),
                    start = Offset(activeCenterX - idleHalfW - 4.dp.toPx(), trackY),
                    end = Offset(activeCenterX + idleHalfW + 4.dp.toPx(), trackY),
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = BrandPrimary.copy(alpha = 0.85f * idleAlpha),
                    start = Offset(activeCenterX - idleHalfW, trackY),
                    end = Offset(activeCenterX + idleHalfW, trackY),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Animated comet streak + fading tail of light
                val trailSpan = abs(headX - tailX)
                if (trailSpan > 1.5f && (flash > 0.01f || trailSpan > 3f)) {
                    val tailAlphaFactor = flash.coerceAtLeast(0.35f)

                    // Outer soft plasma bloom tail
                    drawLine(
                        brush = Brush.linearGradient(
                            0.0f to Color.Transparent,
                            0.45f to BrandPrimary.copy(alpha = 0.16f * tailAlphaFactor),
                            0.82f to BrandPrimary.copy(alpha = 0.42f * tailAlphaFactor),
                            1.0f to BrandPrimary.copy(alpha = 0.68f * tailAlphaFactor),
                            start = Offset(tailX, trackY),
                            end = Offset(headX, trackY)
                        ),
                        start = Offset(tailX, trackY),
                        end = Offset(headX, trackY),
                        strokeWidth = 9.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Crisp high-energy cyan-to-white comet streak core
                    drawLine(
                        brush = Brush.linearGradient(
                            0.0f to Color.Transparent,
                            0.35f to BrandPrimary.copy(alpha = 0.28f * tailAlphaFactor),
                            0.78f to BrandPrimary.copy(alpha = 0.92f * tailAlphaFactor),
                            0.94f to Color.White.copy(alpha = 0.95f * tailAlphaFactor),
                            1.0f to Color.White.copy(alpha = tailAlphaFactor),
                            start = Offset(tailX, trackY),
                            end = Offset(headX, trackY)
                        ),
                        start = Offset(tailX, trackY),
                        end = Offset(headX, trackY),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Bright comet head orb + radial starlight flare while streaking or landing
                val headGlow = (flash * 0.95f + flare * 0.85f).coerceIn(0f, 1f)
                if (headGlow > 0.01f) {
                    val orbX = if (trailSpan > 1.5f) headX else activeCenterX
                    val haloR = 16.dp.toPx() * (0.85f + 0.3f * headGlow)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.95f * headGlow),
                                BrandPrimary.copy(alpha = 0.70f * headGlow),
                                BrandPrimary.copy(alpha = 0.16f * headGlow),
                                Color.Transparent
                            ),
                            center = Offset(orbX, trackY),
                            radius = haloR
                        ),
                        radius = haloR,
                        center = Offset(orbX, trackY)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = headGlow),
                        radius = 3.2.dp.toPx(),
                        center = Offset(orbX, trackY)
                    )
                }
            }
        }
    }
}
