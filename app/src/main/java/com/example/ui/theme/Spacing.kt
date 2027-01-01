package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reusable spacing scale for LocalCast (Phone & 10-foot Android TV).
 * Core scale: 4, 8, 12, 16, 24, 32 dp.
 * Use smaller gaps (4-8 dp) for related content and larger gaps (24-32 dp)
 * between independent sections. Minimum touch target follows Android 48 dp.
 */
@Immutable
data class LocalCastSpacing(
    val xxs: Dp = SpaceXxs,
    val xs: Dp = SpaceXs,
    val sm: Dp = SpaceSm,
    val md: Dp = SpaceMd,
    val lg: Dp = SpaceLg,
    val xl: Dp = SpaceXl,
    val screenMarginMobile: Dp = SpaceMd,
    val screenMarginTv: Dp = SpaceLg,
    val cardPadding: Dp = SpaceMd,
    val cardPaddingCompact: Dp = SpaceSm,
    val dialogPadding: Dp = SpaceLg,
    val inlineGap: Dp = SpaceXxs,
    val itemGap: Dp = SpaceXs,
    val listGap: Dp = SpaceSm,
    val sectionGap: Dp = SpaceLg,
    val sectionGapLarge: Dp = SpaceXl,
    val minTouchTarget: Dp = MinTouchTarget
)

val SpaceXxs: Dp = 4.dp
val SpaceXs: Dp = 8.dp
val SpaceSm: Dp = 12.dp
val SpaceMd: Dp = 16.dp
val SpaceLg: Dp = 24.dp
val SpaceXl: Dp = 32.dp
val MinTouchTarget: Dp = 48.dp

val AppSpacing = LocalCastSpacing()

val LocalSpacing = staticCompositionLocalOf { AppSpacing }
