package com.example.localcast.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.model.PspButtonConfig
import com.example.localcast.model.PspHudPreset
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EditorContentDark
import com.example.ui.theme.EditorDisplayBg
import com.example.ui.theme.EditorSurfaceDark
import com.example.ui.theme.EditorSurfaceLight
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.OnBrandPrimary
import com.example.ui.theme.SurfaceOverlay
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Free Fire-inspired floating dark tactical HUD Customization Console.
 * Placed at top-center in landscape Edit Mode with:
 * - Preset selector (< HUD 1 / HUD 2 / HUD 3 >)
 * - Cancel/Exit, Save, Reset Individual Button, Reset All
 * - Visibility ON/OFF toggle for the selected control
 * - Live Opacity (0-100%) and Size (20-200%) sliders
 * - 4-way precision micro-nudge D-pad arrows
 * - Collapsible drawer toggle so users can freely drag controls under the top-center area
 */
@Composable
fun PspHudEditorPanel(
    activePreset: PspHudPreset,
    selectedConfig: PspButtonConfig,
    hasUnsavedChanges: Boolean,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit,
    onPreviousPreset: () -> Unit,
    onNextPreset: () -> Unit,
    onOpacityChange: (Int) -> Unit,
    onSizeChange: (Int) -> Unit,
    onToggleVisibility: () -> Unit,
    onNudge: (dxFraction: Float, dyFraction: Float) -> Unit,
    onResetSelected: () -> Unit,
    onResetAll: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panelBg = SurfaceOverlay
    val tileLight = EditorSurfaceLight
    val tileDark = EditorSurfaceDark

    Column(
        modifier = modifier.widthIn(min = 310.dp, max = 415.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isCollapsed) {
            // Minimized compact pill so user can easily drag controls behind the panel
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                    .background(panelBg)
                    .border(1.dp, AmberPending.copy(alpha = 0.55f), RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${activePreset.label} • ${selectedConfig.id.displayName}",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AmberPending.copy(alpha = 0.22f))
                        .border(1.dp, AmberPending, RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleCollapse)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("hud_editor_expand_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Panel", color = AmberPending, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Expand HUD Panel", tint = AmberPending, modifier = Modifier.size(16.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (hasUnsavedChanges) NeonEmerald else DarkSurfaceVariant)
                        .clickable(onClick = onSave)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Save",
                        color = if (hasUnsavedChanges) Color.Black else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            return@Column
        }

        // Expanded Free Fire-style Tactical Editor Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(panelBg)
                .border(1.dp, DarkBorder, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Row 1: [Cancel/Exit] [ < ] [ HUD 1 ] [ > ] [ Save ]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorActionTile(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDesc = "Cancel & Exit Editor",
                    bgColor = tileLight,
                    contentColor = EditorContentDark,
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(0.95f)
                        .testTag("hud_editor_cancel_button")
                )
                EditorActionTile(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDesc = "Previous Preset",
                    bgColor = tileLight,
                    contentColor = EditorContentDark,
                    onClick = onPreviousPreset,
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("hud_preset_prev_button")
                )
                Box(
                    modifier = Modifier
                        .weight(1.45f)
                        .minimumInteractiveComponentSize()
                        .height(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(EditorDisplayBg)
                        .border(1.dp, AmberPending.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        .clickable(onClick = onNextPreset)
                        .testTag("hud_preset_label"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = activePreset.label,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }
                EditorActionTile(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDesc = "Next Preset",
                    bgColor = tileLight,
                    contentColor = EditorContentDark,
                    onClick = onNextPreset,
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("hud_preset_next_button")
                )
                EditorActionTile(
                    icon = Icons.Default.Save,
                    label = "Save",
                    contentDesc = "Save HUD Preset",
                    bgColor = if (hasUnsavedChanges) AmberPending else tileDark,
                    contentColor = if (hasUnsavedChanges) OnBrandPrimary else TextSecondary,
                    onClick = onSave,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("hud_editor_save_button")
                )
            }

            // Row 2: [ Visible ON/OFF ] [ Reset Selected ] [ Reset All ]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorActionTile(
                    icon = if (selectedConfig.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    label = if (selectedConfig.visible) "Visible: ON" else "Hidden",
                    contentDesc = "Toggle Button Visibility",
                    bgColor = if (selectedConfig.visible) CyanAccent.copy(alpha = 0.2f) else CoralWarning.copy(alpha = 0.22f),
                    contentColor = if (selectedConfig.visible) CyanAccent else CoralWarning,
                    borderColor = if (selectedConfig.visible) CyanAccent.copy(alpha = 0.65f) else CoralWarning.copy(alpha = 0.7f),
                    onClick = onToggleVisibility,
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("hud_editor_visibility_toggle")
                )
                EditorActionTile(
                    icon = Icons.Default.RestartAlt,
                    label = "Reset Btn",
                    contentDesc = "Reset Selected Button",
                    bgColor = tileLight,
                    contentColor = EditorContentDark,
                    onClick = onResetSelected,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hud_editor_reset_button")
                )
                EditorActionTile(
                    icon = Icons.Default.Restore,
                    label = "Reset All",
                    contentDesc = "Reset All Buttons",
                    bgColor = tileDark,
                    contentColor = TextPrimary,
                    borderColor = DarkBorder,
                    onClick = onResetAll,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hud_editor_reset_all_button")
                )
            }

            // Selected Control Status Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Adjust: ${selectedConfig.id.displayName}",
                    color = AmberPending,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "X:${(selectedConfig.xFraction * 100f).roundToInt()}%  Y:${(selectedConfig.yFraction * 100f).roundToInt()}%",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Bottom Adjustment Grid: Left = Opacity & Size Sliders | Right = 4-Way Micro-Nudge D-Pad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sliders Column
                Column(
                    modifier = Modifier.weight(1.65f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Opacity Slider (0% - 100%)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Opacity", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("${selectedConfig.opacityPercent}%", color = AmberPending, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = selectedConfig.opacityPercent.toFloat(),
                        onValueChange = { onOpacityChange(it.roundToInt()) },
                        valueRange = PspButtonConfig.MIN_OPACITY_PERCENT.toFloat()..PspButtonConfig.MAX_OPACITY_PERCENT.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = AmberPending,
                            inactiveTrackColor = DarkSurfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .testTag("hud_editor_opacity_slider")
                    )

                    // Size Slider (20% - 200%)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Size", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("${selectedConfig.sizePercent}%", color = AmberPending, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = selectedConfig.sizePercent.toFloat(),
                        onValueChange = { onSizeChange(it.roundToInt()) },
                        valueRange = PspButtonConfig.MIN_SIZE_PERCENT.toFloat()..PspButtonConfig.MAX_SIZE_PERCENT.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = AmberPending,
                            inactiveTrackColor = DarkSurfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .testTag("hud_editor_size_slider")
                    )
                }

                // Right Column: Free Fire-style 4-Way Micro-Nudge Pad (Left | Up/Down | Right)
                val nudgeStepX = 0.01f
                val nudgeStepY = 0.015f
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NudgeKeyTile(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDesc = "Move Left",
                        onClick = { onNudge(-nudgeStepX, 0f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .testTag("hud_nudge_left")
                    )
                    Column(
                        modifier = Modifier.weight(1.15f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        NudgeKeyTile(
                            icon = Icons.Default.KeyboardArrowUp,
                            contentDesc = "Move Up",
                            onClick = { onNudge(0f, -nudgeStepY) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(31.5.dp)
                                .testTag("hud_nudge_up")
                        )
                        NudgeKeyTile(
                            icon = Icons.Default.KeyboardArrowDown,
                            contentDesc = "Move Down",
                            onClick = { onNudge(0f, nudgeStepY) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(31.5.dp)
                                .testTag("hud_nudge_down")
                        )
                    }
                    NudgeKeyTile(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDesc = "Move Right",
                        onClick = { onNudge(nudgeStepX, 0f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp)
                            .testTag("hud_nudge_right")
                    )
                }
            }
        }

        // Bottom Collapse Handle (▲) just like Free Fire's HUD panel
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .width(58.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(panelBg)
                .border(1.dp, DarkBorder, RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .clickable(onClick = onToggleCollapse)
                .testTag("hud_editor_collapse_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = "Collapse HUD Panel",
                tint = TextPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun EditorActionTile(
    icon: ImageVector,
    contentDesc: String,
    bgColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    borderColor: Color = Color.Transparent
) {
    Row(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .then(if (borderColor != Color.Transparent) Modifier.border(1.dp, borderColor, RoundedCornerShape(6.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        if (!label.isNullOrBlank()) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = contentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NudgeKeyTile(
    icon: ImageVector,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(EditorDisplayBg)
            .border(1.dp, DarkBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = TextPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}
