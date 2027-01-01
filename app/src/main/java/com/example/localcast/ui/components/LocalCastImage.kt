package com.example.localcast.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted

/**
 * Standardized media aspect ratio tokens by role.
 */
object AppImageRatio {
    const val FEATURE_COVER = 16f / 9f
    const val THUMBNAIL_WIDE = 16f / 9f
    const val THUMBNAIL_CLASSIC = 4f / 3f
    const val SQUARE = 1f
}

/**
 * Reusable cached, downsampled, placeholder-backed image composable for LocalCast.
 * Always fills a pre-reserved parent container (aspectRatio / size) to avoid layout jumps.
 */
@Composable
fun LocalCastMediaImage(
    data: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    placeholderIcon: ImageVector? = null,
    placeholderTint: Color = TextMuted,
    placeholderBackground: Color = DarkSurfaceVariant,
    targetWidthPx: Int = 0,
    targetHeightPx: Int = 0,
    crossfadeMs: Int = 150
) {
    val context = LocalContext.current
    val request = remember(data, targetWidthPx, targetHeightPx, crossfadeMs) {
        if (data == null) {
            null
        } else {
            ImageRequest.Builder(context)
                .data(data)
                .apply {
                    if (targetWidthPx > 0 && targetHeightPx > 0) {
                        size(targetWidthPx, targetHeightPx)
                    }
                }
                .precision(Precision.INEXACT)
                .bitmapConfig(Bitmap.Config.RGB_565)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .crossfade(crossfadeMs)
                .build()
        }
    }

    Box(
        modifier = modifier.background(placeholderBackground),
        contentAlignment = Alignment.Center
    ) {
        if (placeholderIcon != null) {
            Icon(
                imageVector = placeholderIcon,
                contentDescription = null,
                tint = placeholderTint,
                modifier = Modifier.size(AppIconSize.xl)
            )
        }
        if (request != null) {
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = contentScale,
                alignment = alignment,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
