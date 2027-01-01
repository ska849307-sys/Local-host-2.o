package com.example.localcast.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.localcast.pairing.PairingService
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary

/**
 * Self-contained, zero-dependency offline QR Code visualizer.
 * Renders the 2D QR matrix provided by PairingService with rounded modules
 * and distinct finder corner markers.
 */
@Composable
fun QrCodeView(
    content: String,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    dotColor: Color = TextPrimary,
    backgroundColor: Color = SurfaceElevated,
    finderColor: Color = BrandPrimary
) {
    val matrix = remember(content) {
        PairingService.getInstance().generateQrMatrix(content)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(1.5.dp, BorderStrong, RoundedCornerShape(16.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().aspectRatio(1f)) {
            val moduleCount = matrix.size
            val cellSize = this.size.width / moduleCount

            for (row in 0 until moduleCount) {
                for (col in 0 until moduleCount) {
                    if (matrix[row][col]) {
                        val isFinder = isFinderModule(row, col, moduleCount)
                        val color = if (isFinder) finderColor else dotColor
                        val left = col * cellSize
                        val top = row * cellSize
                        val inset = cellSize * 0.08f

                        drawRoundRect(
                            color = color,
                            topLeft = Offset(left + inset, top + inset),
                            size = Size(cellSize - inset * 2, cellSize - inset * 2),
                            cornerRadius = CornerRadius(cellSize * 0.25f, cellSize * 0.25f)
                        )
                    }
                }
            }
        }
    }
}

private fun isFinderModule(row: Int, col: Int, size: Int): Boolean {
    // Top-Left (0..6, 0..6)
    if (row < 7 && col < 7) return true
    // Top-Right (0..6, size-7..size-1)
    if (row < 7 && col >= size - 7) return true
    // Bottom-Left (size-7..size-1, 0..6)
    if (row >= size - 7 && col < 7) return true
    return false
}
