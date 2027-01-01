package com.example.localcast.ui.mobile

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.localcast.model.PspButtonConfig
import com.example.localcast.model.PspHudButtonId
import com.example.localcast.model.PspHudDefaults
import com.example.localcast.model.PspHudPreset
import com.example.localcast.model.PspHudState
import com.example.localcast.remote.TvRemoteAction
import com.example.localcast.remote.TvRemoteEventType
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.PspCircleRed
import com.example.ui.theme.PspCrossBlue
import com.example.ui.theme.PspDpadPressed
import com.example.ui.theme.PspDpadSlate
import com.example.ui.theme.PspSquarePink
import com.example.ui.theme.PspTriangleGreen
import com.example.ui.theme.SurfaceOverlay
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

private data class ButtonBaseMetrics(val widthDp: Dp, val heightDp: Dp)

private fun baseMetricsFor(id: PspHudButtonId): ButtonBaseMetrics = when (id) {
    PspHudButtonId.DPAD -> ButtonBaseMetrics(134.dp, 134.dp)
    PspHudButtonId.ANALOG -> ButtonBaseMetrics(92.dp, 92.dp)
    PspHudButtonId.CROSS,
    PspHudButtonId.CIRCLE,
    PspHudButtonId.SQUARE,
    PspHudButtonId.TRIANGLE -> ButtonBaseMetrics(54.dp, 54.dp)
    PspHudButtonId.L1,
    PspHudButtonId.R1 -> ButtonBaseMetrics(96.dp, 44.dp)
    PspHudButtonId.L2,
    PspHudButtonId.R2 -> ButtonBaseMetrics(82.dp, 38.dp)
    PspHudButtonId.SELECT,
    PspHudButtonId.START -> ButtonBaseMetrics(78.dp, 34.dp)
    PspHudButtonId.SKIP -> ButtonBaseMetrics(86.dp, 38.dp)
}

/**
 * Full-Screen Horizontal (Landscape) PSP Gamepad with integrated Free Fire-style
 * Advanced HUD Editor (Drag & Drop, per-button Size 20-200%, Opacity 0-100%,
 * Visibility ON/OFF, X/Y micro-nudger, HUD 1/2/3 Presets, Reset Individual / Reset All,
 * Save & Cancel with permanent local persistence).
 */
@Composable
fun FullScreenHorizontalPspGamepad(
    hudState: PspHudState,
    initialEditMode: Boolean = false,
    statusSubtitle: String,
    isConnected: Boolean,
    isBtGamepadConnected: Boolean = false,
    btDeviceName: String = "",
    btHidModeLabel: String = "BT Gamepad",
    btPacketsSent: Long = 0L,
    onOpenBtGamepadDialog: () -> Unit = {},
    isGamepadImeSelected: Boolean = false,
    isGamepadImeEnabled: Boolean = false,
    onSetupGamepadImeOnTv: () -> Unit = {},
    onSelectPreset: (PspHudPreset) -> Unit,
    onSaveHudState: (PspHudState) -> Unit,
    onExitFullScreen: () -> Unit,
    onAction: (TvRemoteAction) -> Unit,
    onGamepadKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit = { act, ev ->
        if (ev != TvRemoteEventType.UP) onAction(act)
    },
    onJoystickKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit = onGamepadKeyEvent,
    onAnalogMove: (Float, Float) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }

    var isEditMode by remember(initialEditMode) { mutableStateOf(initialEditMode) }
    var draftState by remember(hudState, isEditMode) { mutableStateOf(hudState) }
    var selectedButtonId by remember { mutableStateOf(PspHudButtonId.CROSS) }
    var isEditorPanelCollapsed by remember { mutableStateOf(false) }
    var hudToastMessage by remember { mutableStateOf<String?>(null) }

    val displayedState = if (isEditMode) draftState else hudState
    val activePreset = displayedState.activePreset
    val activeLayout = displayedState.currentLayout
    val hasUnsavedChanges = isEditMode && draftState != hudState

    LaunchedEffect(hudToastMessage) {
        if (hudToastMessage != null) {
            delay(1800L)
            hudToastMessage = null
        }
    }

    // Ensure no keys remain stuck on TV when entering Edit Mode or closing full-screen gamepad
    LaunchedEffect(isEditMode) {
        if (isEditMode) {
            onAction(TvRemoteAction.GAME_RELEASE_ALL)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onAction(TvRemoteAction.GAME_RELEASE_ALL)
        }
    }

    fun cancelEditMode() {
        draftState = hudState
        isEditMode = false
        isEditorPanelCollapsed = false
        if (initialEditMode) {
            onExitFullScreen()
        }
    }

    BackHandler {
        if (isEditMode) {
            cancelEditMode()
        } else {
            onExitFullScreen()
        }
    }

    DisposableEffect(activity) {
        val previousOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        try {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            activity?.window?.let { window ->
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            }
        } catch (_: Exception) {}

        onDispose {
            try {
                activity?.window?.let { window ->
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
                activity?.requestedOrientation = previousOrientation
            } catch (_: Exception) {}
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("psp_fullscreen_container")
    ) {
        val density = LocalDensity.current
        val containerWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
        val containerHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }

        // Subtle alignment grid overlay in Edit Mode (Free Fire tactical look)
        if (isEditMode) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = 12
                val rows = 6
                val gridColor = Color.White.copy(alpha = 0.05f)
                val centerGuide = AmberPending.copy(alpha = 0.12f)
                for (i in 1 until cols) {
                    val x = size.width * (i.toFloat() / cols)
                    drawLine(
                        color = if (i == cols / 2) centerGuide else gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = if (i == cols / 2) 1.5f else 1f
                    )
                }
                for (j in 1 until rows) {
                    val y = size.height * (j.toFloat() / rows)
                    drawLine(
                        color = if (j == rows / 2) centerGuide else gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (j == rows / 2) 1.5f else 1f
                    )
                }
            }
        }

        fun updateSelectedButton(transform: (PspButtonConfig) -> PspButtonConfig) {
            val currentLayout = draftState.currentLayout
            val updatedLayout = currentLayout.updateButton(selectedButtonId, transform)
            draftState = draftState.withPresetLayout(draftState.activePreset, updatedLayout)
        }

        // Render all 12 customizable PSP buttons at their exact normalized positions, sizes, & opacities
        PspHudButtonId.entries.forEach { buttonId ->
            val config = activeLayout.getButton(buttonId)
            // In Play Mode, completely skip hidden buttons; in Edit Mode show dimmed so they can be re-enabled
            if (!isEditMode && !config.visible) return@forEach

            val metrics = baseMetricsFor(buttonId)
            val scale = config.scaleFactor
            // Cap rendered dimensions gracefully to 82% of shortest screen side so 200% never breaks layout
            val maxAllowedW = maxWidth * 0.45f
            val maxAllowedH = maxHeight * 0.78f
            val rawW = (metrics.widthDp * scale).coerceAtLeast(22.dp)
            val rawH = (metrics.heightDp * scale).coerceAtLeast(22.dp)
            val fitFactor = minOf(
                if (rawW > maxAllowedW) maxAllowedW / rawW else 1f,
                if (rawH > maxAllowedH) maxAllowedH / rawH else 1f
            )
            val finalW = rawW * fitFactor
            val finalH = rawH * fitFactor
            val finalWPx = with(density) { finalW.toPx() }
            val finalHPx = with(density) { finalH.toPx() }

            val halfW = finalWPx / 2f
            val halfH = finalHPx / 2f
            val clampedCenterX = (config.xFraction * containerWidthPx).coerceIn(halfW, (containerWidthPx - halfW).coerceAtLeast(halfW))
            val clampedCenterY = (config.yFraction * containerHeightPx).coerceIn(halfH, (containerHeightPx - halfH).coerceAtLeast(halfH))
            val offsetX = (clampedCenterX - halfW).roundToInt()
            val offsetY = (clampedCenterY - halfH).roundToInt()

            val isSelected = isEditMode && selectedButtonId == buttonId
            val effectiveAlpha = when {
                isEditMode && !config.visible -> 0.24f
                isEditMode -> config.alphaFactor.coerceAtLeast(0.18f) // keep faintly visible even at 0% while editing
                else -> config.alphaFactor
            }

            val latestOnDrag by rememberUpdatedState { dragDelta: Offset ->
                val minFracX = (halfW / containerWidthPx).coerceIn(0.02f, 0.48f)
                val maxFracX = (1f - minFracX).coerceAtLeast(minFracX)
                val minFracY = (halfH / containerHeightPx).coerceIn(0.03f, 0.48f)
                val maxFracY = (1f - minFracY).coerceAtLeast(minFracY)

                val curLayout = draftState.currentLayout
                val curBtn = curLayout.getButton(buttonId)
                val nextX = (curBtn.xFraction + (dragDelta.x / containerWidthPx)).coerceIn(minFracX, maxFracX)
                val nextY = (curBtn.yFraction + (dragDelta.y / containerHeightPx)).coerceIn(minFracY, maxFracY)
                val nextLayout = curLayout.updateButton(buttonId) {
                    it.copy(xFraction = nextX, yFraction = nextY)
                }
                draftState = draftState.withPresetLayout(draftState.activePreset, nextLayout)
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .size(finalW, finalH)
                    .then(
                        if (isEditMode) {
                            Modifier
                                .pointerInput(buttonId) {
                                    detectTapGestures(
                                        onTap = { selectedButtonId = buttonId }
                                    )
                                }
                                .pointerInput(buttonId, containerWidthPx, containerHeightPx) {
                                    detectDragGestures(
                                        onDragStart = { selectedButtonId = buttonId },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            latestOnDrag(dragAmount)
                                        }
                                    )
                                }
                        } else Modifier
                    )
                    .testTag("psp_hud_btn_${buttonId.key.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                // Button visual with per-button opacity
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(effectiveAlpha),
                    contentAlignment = Alignment.Center
                ) {
                    PspHudControlContent(
                        id = buttonId,
                        width = finalW,
                        height = finalH,
                        isPlayInteractive = !isEditMode,
                        isBtGamepadConnected = isBtGamepadConnected,
                        onGamepadKeyEvent = onGamepadKeyEvent,
                        onJoystickKeyEvent = onJoystickKeyEvent,
                        onAnalogMove = onAnalogMove
                    )
                }

                // Edit Mode Selection Glow Ring / Hidden Badge
                if (isEditMode) {
                    val ringShape = when (buttonId) {
                        PspHudButtonId.ANALOG,
                        PspHudButtonId.CROSS,
                        PspHudButtonId.CIRCLE,
                        PspHudButtonId.SQUARE,
                        PspHudButtonId.TRIANGLE -> CircleShape
                        else -> RoundedCornerShape(12.dp)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = when {
                                    isSelected -> AmberPending
                                    !config.visible -> CoralWarning.copy(alpha = 0.65f)
                                    else -> Color.White.copy(alpha = 0.22f)
                                },
                                shape = ringShape
                            )
                    )
                    if (!config.visible) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(RoundedCornerShape(4.dp))
                                .background(CoralWarning)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("OFF", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Top-Center Overlay: Play Mode Mini Bar OR Free Fire Tactical Editor Panel
        if (isEditMode) {
            val selectedConfig = activeLayout.getButton(selectedButtonId)
            PspHudEditorPanel(
                activePreset = activePreset,
                selectedConfig = selectedConfig,
                hasUnsavedChanges = hasUnsavedChanges,
                isCollapsed = isEditorPanelCollapsed,
                onToggleCollapse = { isEditorPanelCollapsed = !isEditorPanelCollapsed },
                onPreviousPreset = {
                    draftState = draftState.copy(activePreset = draftState.activePreset.previous())
                },
                onNextPreset = {
                    draftState = draftState.copy(activePreset = draftState.activePreset.next())
                },
                onOpacityChange = { newOpacity ->
                    updateSelectedButton { it.copy(opacityPercent = newOpacity) }
                },
                onSizeChange = { newSize ->
                    updateSelectedButton { it.copy(sizePercent = newSize) }
                },
                onToggleVisibility = {
                    updateSelectedButton { it.copy(visible = !it.visible) }
                },
                onNudge = { dx, dy ->
                    updateSelectedButton {
                        it.copy(
                            xFraction = (it.xFraction + dx).coerceIn(0.03f, 0.97f),
                            yFraction = (it.yFraction + dy).coerceIn(0.05f, 0.95f)
                        )
                    }
                },
                onResetSelected = {
                    val defaultBtn = PspHudDefaults.defaultButton(selectedButtonId, draftState.activePreset)
                    updateSelectedButton { defaultBtn }
                    hudToastMessage = "Reset ${selectedButtonId.displayName}"
                },
                onResetAll = {
                    val resetLayout = PspHudDefaults.defaultLayout(draftState.activePreset)
                    draftState = draftState.withPresetLayout(draftState.activePreset, resetLayout)
                    hudToastMessage = "Reset All (${draftState.activePreset.label})"
                },
                onSave = {
                    onSaveHudState(draftState)
                    hudToastMessage = "✓ ${draftState.activePreset.label} Saved!"
                    isEditMode = false
                    isEditorPanelCollapsed = false
                },
                onCancel = { cancelEditMode() },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        } else {
            // Compact Top-Center Play Mode Bar (never blocks triggers or face buttons)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceCard.copy(alpha = 0.88f))
                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isBtGamepadConnected || isConnected) NeonEmerald else CyanAccent)
                )
                Text(
                    text = if (isBtGamepadConnected && btDeviceName.isNotBlank()) btDeviceName else statusSubtitle,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )

                // Hardware Bluetooth HID Gamepad status / 1-tap connect pill (works directly in PPSSPP!)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isBtGamepadConnected) NeonEmerald.copy(alpha = 0.18f)
                            else AmberPending.copy(alpha = 0.22f)
                        )
                        .border(
                            1.dp,
                            if (isBtGamepadConnected) NeonEmerald.copy(alpha = 0.75f)
                            else AmberPending.copy(alpha = 0.85f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onOpenBtGamepadDialog() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("psp_fs_bt_gamepad_pill")
                ) {
                    Text(
                        text = when {
                            isBtGamepadConnected && btPacketsSent > 0L -> "$btHidModeLabel ✓ • $btPacketsSent"
                            isBtGamepadConnected -> "$btHidModeLabel ✓"
                            else -> "Connect BT (PPSSPP)"
                        },
                        color = if (isBtGamepadConnected) NeonEmerald else AmberPending,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Quick Preset Switcher Pill (HUD 1 / HUD 2 / HUD 3)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AmberPending.copy(alpha = 0.16f))
                        .border(1.dp, AmberPending.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                        .clickable {
                            val next = activePreset.next()
                            onSelectPreset(next)
                            hudToastMessage = "Switched to ${next.label}"
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("psp_play_preset_pill")
                ) {
                    Text(
                        text = activePreset.label,
                        color = AmberPending,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Quick Home button for TV
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurfaceVariant)
                        .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
                        .clickable { onAction(TvRemoteAction.HOME) }
                        .testTag("psp_fs_home_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Home, contentDescription = "TV Home", tint = TextSecondary, modifier = Modifier.size(16.dp))
                }

                // Edit HUD Button (Enters Free Fire HUD Editor)
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurfaceVariant)
                        .border(1.dp, CyanAccent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .clickable {
                            draftState = hudState
                            isEditMode = true
                            isEditorPanelCollapsed = false
                        }
                        .padding(horizontal = 8.dp)
                        .testTag("psp_fs_edit_hud_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "Edit HUD", tint = CyanAccent, modifier = Modifier.size(16.dp))
                    Text("Edit HUD", color = CyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Exit Full Screen
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyanAccent.copy(alpha = 0.16f))
                        .border(1.dp, CyanAccent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onExitFullScreen)
                        .padding(horizontal = 8.dp)
                        .testTag("gamepad_exit_fullscreen_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Full Screen", tint = CyanAccent, modifier = Modifier.size(16.dp))
                    Text("Exit", color = CyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Brief confirmation toast pill at bottom-center (Save / Reset / Preset Switch)
        AnimatedVisibility(
            visible = hudToastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceOverlay)
                    .border(1.dp, NeonEmerald.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = hudToastMessage.orEmpty(),
                    color = NeonEmerald,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PspHudControlContent(
    id: PspHudButtonId,
    width: Dp,
    height: Dp,
    isPlayInteractive: Boolean,
    isBtGamepadConnected: Boolean,
    onGamepadKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit,
    onJoystickKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit,
    onAnalogMove: (Float, Float) -> Unit
) {
    val scaleRatio = (width / baseMetricsFor(id).widthDp).coerceIn(0.35f, 1.85f)

    when (id) {
        PspHudButtonId.DPAD -> {
            val cellSize = (width * 0.34f).coerceAtLeast(12.dp)
            val fontSp = (14f * scaleRatio).coerceIn(8f, 24f).sp
            Box(modifier = Modifier.fillMaxSize()) {
                HudDirArm(
                    symbol = "▲",
                    size = cellSize,
                    fontSp = fontSp,
                    isPlayInteractive = isPlayInteractive,
                    modifier = Modifier.align(Alignment.TopCenter),
                    onDown = { onGamepadKeyEvent(TvRemoteAction.DPAD_UP, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.DPAD_UP, TvRemoteEventType.UP) }
                )
                HudDirArm(
                    symbol = "▼",
                    size = cellSize,
                    fontSp = fontSp,
                    isPlayInteractive = isPlayInteractive,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onDown = { onGamepadKeyEvent(TvRemoteAction.DPAD_DOWN, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.DPAD_DOWN, TvRemoteEventType.UP) }
                )
                HudDirArm(
                    symbol = "◀",
                    size = cellSize,
                    fontSp = fontSp,
                    isPlayInteractive = isPlayInteractive,
                    modifier = Modifier.align(Alignment.CenterStart),
                    onDown = { onGamepadKeyEvent(TvRemoteAction.DPAD_LEFT, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.DPAD_LEFT, TvRemoteEventType.UP) }
                )
                HudDirArm(
                    symbol = "▶",
                    size = cellSize,
                    fontSp = fontSp,
                    isPlayInteractive = isPlayInteractive,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    onDown = { onGamepadKeyEvent(TvRemoteAction.DPAD_RIGHT, TvRemoteEventType.DOWN) },
                    onUp = { onGamepadKeyEvent(TvRemoteAction.DPAD_RIGHT, TvRemoteEventType.UP) }
                )
                // Center pivot
                var centerPressed by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(cellSize * 0.72f)
                        .clip(CircleShape)
                        .background(if (centerPressed) CyanAccent.copy(alpha = 0.35f) else DarkSurfaceVariant)
                        .border(1.dp, CyanAccent.copy(alpha = if (centerPressed) 0.9f else 0.45f), CircleShape)
                        .pspHoldGesture(
                            enabled = isPlayInteractive,
                            onPressedChange = { centerPressed = it },
                            onDown = { onGamepadKeyEvent(TvRemoteAction.DPAD_OK, TvRemoteEventType.DOWN) },
                            onUp = { onGamepadKeyEvent(TvRemoteAction.DPAD_OK, TvRemoteEventType.UP) }
                        )
                )
            }
        }

        PspHudButtonId.ANALOG -> {
            HudAnalogStickControl(
                outerSize = minOf(width, height),
                isPlayInteractive = isPlayInteractive,
                isBtGamepadConnected = isBtGamepadConnected,
                onJoystickKeyEvent = onJoystickKeyEvent,
                onAnalogMove = onAnalogMove
            )
        }

        PspHudButtonId.CROSS -> HudFaceButtonControl(
            symbol = "✕",
            color = PspCrossBlue,
            fontSp = (20f * scaleRatio).coerceIn(9f, 36f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_CROSS, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_CROSS, TvRemoteEventType.UP) }
        )

        PspHudButtonId.CIRCLE -> HudFaceButtonControl(
            symbol = "○",
            color = PspCircleRed,
            fontSp = (20f * scaleRatio).coerceIn(9f, 36f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_CIRCLE, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_CIRCLE, TvRemoteEventType.UP) }
        )

        PspHudButtonId.SQUARE -> HudFaceButtonControl(
            symbol = "□",
            color = PspSquarePink,
            fontSp = (20f * scaleRatio).coerceIn(9f, 36f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_SQUARE, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_SQUARE, TvRemoteEventType.UP) }
        )

        PspHudButtonId.TRIANGLE -> HudFaceButtonControl(
            symbol = "△",
            color = PspTriangleGreen,
            fontSp = (20f * scaleRatio).coerceIn(9f, 36f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_TRIANGLE, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_TRIANGLE, TvRemoteEventType.UP) }
        )

        PspHudButtonId.L1 -> HudShoulderControl(
            label = "L1",
            accent = CyanAccent,
            fontSp = (14f * scaleRatio).coerceIn(8f, 24f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_L1, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_L1, TvRemoteEventType.UP) }
        )

        PspHudButtonId.R1 -> HudShoulderControl(
            label = "R1",
            accent = CyanAccent,
            fontSp = (14f * scaleRatio).coerceIn(8f, 24f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_R1, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_R1, TvRemoteEventType.UP) }
        )

        PspHudButtonId.L2 -> HudShoulderControl(
            label = "L2",
            accent = AmberPending,
            fontSp = (13f * scaleRatio).coerceIn(8f, 22f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_L2, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_L2, TvRemoteEventType.UP) }
        )

        PspHudButtonId.R2 -> HudShoulderControl(
            label = "R2",
            accent = AmberPending,
            fontSp = (13f * scaleRatio).coerceIn(8f, 22f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_R2, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_R2, TvRemoteEventType.UP) }
        )

        PspHudButtonId.SELECT -> HudPillControl(
            label = "SELECT",
            fontSp = (11f * scaleRatio).coerceIn(7f, 18f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_SELECT, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_SELECT, TvRemoteEventType.UP) }
        )

        PspHudButtonId.START -> HudPillControl(
            label = "START",
            fontSp = (11f * scaleRatio).coerceIn(7f, 18f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_START, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_START, TvRemoteEventType.UP) }
        )

        PspHudButtonId.SKIP -> HudShoulderControl(
            label = "SKIP »»",
            accent = AmberPending,
            fontSp = (12f * scaleRatio).coerceIn(7f, 20f).sp,
            isPlayInteractive = isPlayInteractive,
            onDown = { onGamepadKeyEvent(TvRemoteAction.GAME_SKIP, TvRemoteEventType.DOWN) },
            onUp = { onGamepadKeyEvent(TvRemoteAction.GAME_SKIP, TvRemoteEventType.UP) }
        )
    }
}

@Composable
internal fun Modifier.pspHoldGesture(
    enabled: Boolean,
    onPressedChange: (Boolean) -> Unit,
    onDown: () -> Unit,
    onUp: () -> Unit
): Modifier {
    val latestOnDown by rememberUpdatedState(onDown)
    val latestOnUp by rememberUpdatedState(onUp)
    val latestOnPressed by rememberUpdatedState(onPressedChange)
    var currentlyHeld by remember { mutableStateOf(false) }

    DisposableEffect(enabled) {
        onDispose {
            if (currentlyHeld) {
                currentlyHeld = false
                latestOnPressed(false)
                latestOnUp()
            }
        }
    }

    if (!enabled) return this
    return this.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            currentlyHeld = true
            latestOnPressed(true)
            latestOnDown()
            try {
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id }
                    if (change == null || !change.pressed) {
                        break
                    }
                    change.consume()
                }
            } finally {
                if (currentlyHeld) {
                    currentlyHeld = false
                    latestOnPressed(false)
                    latestOnUp()
                }
            }
        }
    }
}

@Composable
private fun HudDirArm(
    symbol: String,
    size: Dp,
    fontSp: androidx.compose.ui.unit.TextUnit,
    isPlayInteractive: Boolean,
    modifier: Modifier,
    onDown: () -> Unit,
    onUp: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPressed) CyanAccent.copy(alpha = 0.35f) else PspDpadSlate)
            .border(1.dp, if (isPressed) CyanAccent else PspDpadPressed, RoundedCornerShape(12.dp))
            .pspHoldGesture(
                enabled = isPlayInteractive,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = TextPrimary, fontSize = fontSp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HudAnalogStickControl(
    outerSize: Dp,
    isPlayInteractive: Boolean,
    isBtGamepadConnected: Boolean,
    onJoystickKeyEvent: (TvRemoteAction, TvRemoteEventType) -> Unit,
    onAnalogMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var activeDirs by remember { mutableStateOf<Set<TvRemoteAction>>(emptySet()) }
    var isStickEngaged by remember { mutableStateOf(false) }
    val latestOnKeyEvent by rememberUpdatedState(onJoystickKeyEvent)
    val latestOnAnalogMove by rememberUpdatedState(onAnalogMove)
    val latestIsBtConnected by rememberUpdatedState(isBtGamepadConnected)

    fun syncDirections(nextDirs: Set<TvRemoteAction>) {
        val prev = activeDirs
        if (prev == nextDirs) return
        for (dir in prev - nextDirs) {
            latestOnKeyEvent(dir, TvRemoteEventType.UP)
        }
        for (dir in nextDirs - prev) {
            latestOnKeyEvent(dir, TvRemoteEventType.DOWN)
        }
        activeDirs = nextDirs
    }

    // Release active stick directions if entering Edit Mode or disposing
    LaunchedEffect(isPlayInteractive) {
        if (!isPlayInteractive) {
            knobOffset = Offset.Zero
            isStickEngaged = false
            syncDirections(emptySet())
            if (latestIsBtConnected) {
                latestOnAnalogMove(0f, 0f)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            for (dir in activeDirs) {
                latestOnKeyEvent(dir, TvRemoteEventType.UP)
            }
            if (latestIsBtConnected) {
                latestOnAnalogMove(0f, 0f)
            }
        }
    }

    Box(
        modifier = Modifier
            .size(outerSize)
            .clip(CircleShape)
            .background(DarkBackground.copy(alpha = 0.88f))
            .border(
                width = if (isStickEngaged || activeDirs.isNotEmpty()) 2.dp else 1.5.dp,
                color = if (isStickEngaged || activeDirs.isNotEmpty()) CyanAccent else CyanAccent.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .then(
                if (isPlayInteractive) {
                    Modifier.pointerInput(outerSize) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = (outerSize * 0.30f).toPx().coerceAtLeast(1f)
                        val deadZone = maxRadius * 0.34f

                        fun updateFromPosition(pos: Offset) {
                            val delta = pos - center
                            val dist = hypot(delta.x, delta.y)
                            val clamped = if (dist > maxRadius && dist > 0f) {
                                Offset(delta.x / dist * maxRadius, delta.y / dist * maxRadius)
                            } else {
                                delta
                            }
                            knobOffset = clamped
                            val normX = (clamped.x / maxRadius).coerceIn(-1f, 1f)
                            val normY = (clamped.y / maxRadius).coerceIn(-1f, 1f)
                            val radialMag = hypot(normX, normY)
                            isStickEngaged = radialMag > 0.12f

                            if (latestIsBtConnected) {
                                if (radialMag > 0.12f) {
                                    latestOnAnalogMove(normX, normY)
                                } else {
                                    latestOnAnalogMove(0f, 0f)
                                }
                            } else {
                                val next = buildSet {
                                    if (clamped.x > deadZone) add(TvRemoteAction.ANALOG_RIGHT)
                                    else if (clamped.x < -deadZone) add(TvRemoteAction.ANALOG_LEFT)
                                    if (clamped.y > deadZone) add(TvRemoteAction.ANALOG_DOWN)
                                    else if (clamped.y < -deadZone) add(TvRemoteAction.ANALOG_UP)
                                }
                                syncDirections(next)
                            }
                        }

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            updateFromPosition(down.position)
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) {
                                        break
                                    }
                                    change.consume()
                                    updateFromPosition(change.position)
                                }
                            } finally {
                                knobOffset = Offset.Zero
                                isStickEngaged = false
                                syncDirections(emptySet())
                                if (latestIsBtConnected) {
                                    latestOnAnalogMove(0f, 0f)
                                }
                            }
                        }
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(outerSize * 0.50f)
                .clip(CircleShape)
                .background(if (isStickEngaged || activeDirs.isNotEmpty()) CyanAccent.copy(alpha = 0.35f) else PspDpadPressed)
                .border(1.5.dp, CyanAccent, CircleShape)
        )
    }
}

@Composable
private fun HudFaceButtonControl(
    symbol: String,
    color: Color,
    fontSp: androidx.compose.ui.unit.TextUnit,
    isPlayInteractive: Boolean,
    onDown: () -> Unit,
    onUp: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(if (isPressed) color.copy(alpha = 0.34f) else DarkBackground.copy(alpha = 0.88f))
            .border(if (isPressed) 3.dp else 2.dp, color, CircleShape)
            .pspHoldGesture(
                enabled = isPlayInteractive,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = if (isPressed) Color.White else color,
            fontSize = fontSp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun HudShoulderControl(
    label: String,
    accent: Color,
    fontSp: androidx.compose.ui.unit.TextUnit,
    isPlayInteractive: Boolean,
    onDown: () -> Unit,
    onUp: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPressed) accent.copy(alpha = 0.32f) else PspDpadSlate.copy(alpha = 0.92f))
            .border(if (isPressed) 2.dp else 1.5.dp, accent.copy(alpha = if (isPressed) 0.95f else 0.5f), RoundedCornerShape(12.dp))
            .pspHoldGesture(
                enabled = isPlayInteractive,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = TextPrimary,
            fontSize = fontSp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun HudPillControl(
    label: String,
    fontSp: androidx.compose.ui.unit.TextUnit,
    isPlayInteractive: Boolean,
    onDown: () -> Unit,
    onUp: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPressed) CyanAccent.copy(alpha = 0.28f) else PspDpadSlate.copy(alpha = 0.92f))
            .border(1.dp, if (isPressed) CyanAccent else DarkBorder, RoundedCornerShape(12.dp))
            .pspHoldGesture(
                enabled = isPlayInteractive,
                onPressedChange = { isPressed = it },
                onDown = onDown,
                onUp = onUp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isPressed) TextPrimary else TextSecondary,
            fontSize = fontSp,
            fontWeight = FontWeight.Bold
        )
    }
}
