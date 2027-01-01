package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Corner radius token scale for LocalCast (Phone & 10-foot Android TV).
 * 5-step scale: 6, 8, 12, 16, 24 dp.
 */
@Immutable
data class LocalCastRadius(
    val xs: Dp = 6.dp,   // Status badges, tiny tags
    val sm: Dp = 8.dp,   // Chips, inline pills, compact controls
    val md: Dp = 12.dp,  // Rows, thumbnails, inputs, secondary buttons
    val lg: Dp = 16.dp,  // Primary cards, grouped panels
    val xl: Dp = 24.dp   // Dialogs, sheets, featured hero cards
)

/**
 * Elevation token scale for LocalCast's OLED dark hierarchy.
 * Prefer flat surfaces, whitespace, and hairlines over heavy drop shadows.
 */
@Immutable
data class LocalCastElevation(
    val none: Dp = 0.dp,     // Flat sections, rows, bordered cards
    val low: Dp = 2.dp,      // Subtle lifted interactive elements
    val medium: Dp = 6.dp,   // Top app bar / floating chrome
    val high: Dp = 8.dp,     // Bottom navigation bar
    val modal: Dp = 16.dp    // Blocking dialogs and overlays
)

val AppRadius = LocalCastRadius()
val AppElevation = LocalCastElevation()

val LocalCastShapes = Shapes(
    extraSmall = RoundedCornerShape(AppRadius.xs),
    small = RoundedCornerShape(AppRadius.sm),
    medium = RoundedCornerShape(AppRadius.md),
    large = RoundedCornerShape(AppRadius.lg),
    extraLarge = RoundedCornerShape(AppRadius.xl)
)
