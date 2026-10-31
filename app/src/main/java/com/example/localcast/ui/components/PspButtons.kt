package com.example.localcast.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.ArrowLeft
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PspCircleRed
import com.example.ui.theme.PspCrossBlue
import com.example.ui.theme.PspSquarePink
import com.example.ui.theme.PspTriangleGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun PspActionCluster(
    scale: Float,
    alpha: Float,
    onButtonPress: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonSize = (56.dp * scale)
    val clusterSize = (160.dp * scale)

    Box(
        modifier = modifier
            .size(clusterSize)
            .testTag("psp_action_cluster"),
        contentAlignment = Alignment.Center
    ) {
        // Triangle (Top)
        PspActionButton(
            symbol = "△",
            color = PspTriangleGreen,
            size = buttonSize,
            alpha = alpha,
            onClick = { onButtonPress("TRIANGLE") },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .testTag("btn_psp_triangle")
        )

        // Circle (Right)
        PspActionButton(
            symbol = "◯",
            color = PspCircleRed,
            size = buttonSize,
            alpha = alpha,
            onClick = { onButtonPress("CIRCLE") },
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .testTag("btn_psp_circle")
        )

        // Cross (Bottom)
        PspActionButton(
            symbol = "✕",
            color = PspCrossBlue,
            size = buttonSize,
            alpha = alpha,
            onClick = { onButtonPress("CROSS") },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .testTag("btn_psp_cross")
        )

        // Square (Left)
        PspActionButton(
            symbol = "▢",
            color = PspSquarePink,
            size = buttonSize,
            alpha = alpha,
            onClick = { onButtonPress("SQUARE") },
            modifier = Modifier
                .align(Alignment.CenterStart)
                .testTag("btn_psp_square")
        )
    }
}

@Composable
fun PspActionButton(
    symbol: String,
    color: Color,
    size: Dp,
    alpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1.0f,
        label = "btn_scale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(animatedScale)
            .shadow(if (isPressed) 2.dp else 6.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color(0xFF2E384D).copy(alpha = alpha),
                        Color(0xFF131A26).copy(alpha = alpha),
                        Color(0xFF090D14).copy(alpha = alpha)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        color.copy(alpha = if (isPressed) 0.9f else 0.45f),
                        DarkBorder
                    )
                ),
                shape = CircleShape
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        onClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = if (isPressed) color else color.copy(alpha = 0.9f),
            fontSize = (size.value * 0.48f).sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun PspDpad(
    scale: Float,
    alpha: Float,
    onDirectionPress: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dpadSize = (160.dp * scale)
    val armWidth = (52.dp * scale)
    val armLength = (56.dp * scale)

    Box(
        modifier = modifier
            .size(dpadSize)
            .testTag("psp_dpad"),
        contentAlignment = Alignment.Center
    ) {
        DpadArm(
            direction = "UP",
            icon = Icons.Default.ArrowDropUp,
            width = armWidth,
            height = armLength,
            alpha = alpha,
            onClick = { onDirectionPress("DPAD_UP") },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        DpadArm(
            direction = "DOWN",
            icon = Icons.Default.ArrowDropDown,
            width = armWidth,
            height = armLength,
            alpha = alpha,
            onClick = { onDirectionPress("DPAD_DOWN") },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        DpadArm(
            direction = "LEFT",
            icon = Icons.Default.ArrowLeft,
            width = armLength,
            height = armWidth,
            alpha = alpha,
            onClick = { onDirectionPress("DPAD_LEFT") },
            modifier = Modifier.align(Alignment.CenterStart)
        )

        DpadArm(
            direction = "RIGHT",
            icon = Icons.Default.ArrowRight,
            width = armLength,
            height = armWidth,
            alpha = alpha,
            onClick = { onDirectionPress("DPAD_RIGHT") },
            modifier = Modifier.align(Alignment.CenterEnd)
        )

        Box(
            modifier = Modifier
                .size(armWidth * 0.7f)
                .clip(CircleShape)
                .background(Color(0xFF131A26).copy(alpha = alpha))
        )
    }
}

@Composable
private fun DpadArm(
    direction: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    width: Dp,
    height: Dp,
    alpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isPressed) Color(0xFF33425B).copy(alpha = alpha)
                else Color(0xFF1C2536).copy(alpha = alpha)
            )
            .border(1.dp, if (isPressed) Color(0xFF00E5FF) else DarkBorder, RoundedCornerShape(8.dp))
            .pointerInput(direction) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        onClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = direction,
            tint = if (isPressed) Color(0xFF00E5FF) else TextPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun PspShoulderTrigger(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(110.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
            .background(
                Brush.verticalGradient(
                    if (isPressed) listOf(Color(0xFF00E5FF), Color(0xFF007A8A))
                    else listOf(Color(0xFF2C394E), Color(0xFF141C28))
                )
            )
            .border(
                1.dp,
                if (isPressed) Color(0xFF00E5FF) else DarkBorder,
                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
            )
            .pointerInput(label) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        onClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isPressed) PureBlack else TextPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
    }
}

@Composable
fun PspPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(
                    if (isPressed) Color(0xFF00E5FF)
                    else Color(0xFF222C3C)
                )
                .border(1.dp, DarkBorder, RoundedCornerShape(7.dp))
                .pointerInput(label) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = {
                            onClick()
                        }
                    )
                }
        )

        Text(
            text = label,
            color = TextMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
