package com.example.localcast.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Standardized optical icon size tokens for LocalCast (Phone & 10-foot Android TV).
 * Core scale: 16, 18, 20, 24, 32, 48 dp.
 */
object AppIconSize {
    val xs: Dp = 16.dp   // Inline badges, chips, compact metadata
    val sm: Dp = 18.dp   // Secondary row icons, list actions
    val md: Dp = 20.dp   // Standard toolbar & button icons
    val lg: Dp = 24.dp   // Primary navigation & card icons
    val xl: Dp = 32.dp   // Player transport & feature icons
    val hero: Dp = 48.dp // Empty states, confirmation dialogs, TV hero
}

/**
 * Shared Material icon wrapper enforcing consistent optical sizing and tint semantics.
 */
@Composable
fun LocalCastIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = AppIconSize.lg,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}

/**
 * Shared icon-only action button guaranteeing a 48dp minimum touch target,
 * consistent optical icon sizing, and a required accessibility label.
 */
@Composable
fun LocalCastIconActionButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconSize: Dp = AppIconSize.md,
    tint: Color = LocalContentColor.current,
    testTag: String? = null
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = if (testTag != null) modifier.testTag(testTag) else modifier
    ) {
        LocalCastIcon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            size = iconSize,
            tint = tint
        )
    }
}
