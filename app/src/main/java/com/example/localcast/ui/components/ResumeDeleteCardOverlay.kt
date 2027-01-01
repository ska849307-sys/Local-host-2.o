package com.example.localcast.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TvFocusBorder
import kotlinx.coroutines.delay

/**
 * Inline themed overlay shown on a held Resume video card with Delete & Cancel buttons
 * matching LocalCast's dark-slate + cyan/coral Material 3 theme (supports both Touch & TV D-Pad).
 */
@Composable
fun ResumeDeleteCardOverlay(
    visible: Boolean,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    compactRow: Boolean = false
) {
    val deleteFocus = remember { FocusRequester() }
    val cancelFocus = remember { FocusRequester() }
    // Ensure TV remote users must release the long-pressed OK key and press again
    // before Delete or Cancel can activate via D-Pad/Enter keys.
    var freshKeyDownStarted by remember(visible) { mutableStateOf(false) }

    BackHandler(enabled = visible) {
        onCancel()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut(),
        modifier = modifier
    ) {
        LaunchedEffect(Unit) {
            try {
                deleteFocus.requestFocus()
            } catch (_: Exception) {
                delay(32L)
                runCatching { deleteFocus.requestFocus() }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurfaceCard.copy(alpha = 0.95f))
                .border(1.5.dp, CyanAccent.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                .onPreviewKeyEvent { ev ->
                    val isSelectKey = ev.key == Key.DirectionCenter ||
                        ev.key == Key.Enter ||
                        ev.key == Key.NumPadEnter ||
                        ev.key == Key.Spacebar
                    when {
                        ev.type == KeyEventType.KeyDown && (ev.key == Key.Back || ev.key == Key.Escape) -> {
                            onCancel()
                            true
                        }
                        isSelectKey && ev.type == KeyEventType.KeyDown -> {
                            if (ev.nativeKeyEvent.repeatCount > 0 || ev.nativeKeyEvent.isLongPress) {
                                // Swallow held-down key repeats so holding OK never auto-clicks Delete
                                true
                            } else {
                                // Genuine fresh key press after the user released the hold
                                freshKeyDownStarted = true
                                false
                            }
                        }
                        isSelectKey && ev.type == KeyEventType.KeyUp -> {
                            if (!freshKeyDownStarted) {
                                // Swallow the KeyUp from releasing the long-press hold that opened this overlay
                                true
                            } else {
                                freshKeyDownStarted = false
                                false
                            }
                        }
                        else -> false
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // absorb stray card click while prompt is visible
                )
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            contentAlignment = Alignment.Center
        ) {
            if (compactRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Delete Resume?",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Clear saved watch position",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(AppSpacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        ThemedResumeActionButton(
                            text = "Delete",
                            isDelete = true,
                            focusRequester = deleteFocus,
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_resume_button")
                        )
                        ThemedResumeActionButton(
                            text = "Cancel",
                            isDelete = false,
                            focusRequester = cancelFocus,
                            onClick = onCancel,
                            modifier = Modifier.testTag("cancel_delete_resume_button")
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = CoralWarning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(AppSpacing.xs))
                        Text(
                            text = "Delete Resume?",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(AppSpacing.xxs))
                    Text(
                        text = "Remove saved watch progress",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanAccent.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(AppSpacing.md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                    ) {
                        ThemedResumeActionButton(
                            text = "Delete",
                            isDelete = true,
                            focusRequester = deleteFocus,
                            onClick = onDelete,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("delete_resume_button")
                        )
                        ThemedResumeActionButton(
                            text = "Cancel",
                            isDelete = false,
                            focusRequester = cancelFocus,
                            onClick = onCancel,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cancel_delete_resume_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemedResumeActionButton(
    text: String,
    isDelete: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val isFocused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.05f else 1f, label = "resumeActionScale")

    val bgColor = when {
        isDelete && isFocused -> CoralWarning.copy(alpha = 0.34f)
        isDelete -> CoralWarning.copy(alpha = 0.18f)
        isFocused -> CyanAccent.copy(alpha = 0.24f)
        else -> DarkSurfaceVariant
    }
    val borderColor = when {
        isDelete && isFocused -> CoralWarning
        isDelete -> CoralWarning.copy(alpha = 0.72f)
        isFocused -> TvFocusBorder
        else -> CyanAccent.copy(alpha = 0.55f)
    }
    val contentColor = when {
        isDelete -> if (isFocused) Color.White else CoralWarning
        else -> if (isFocused) Color.White else CyanAccent
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (isFocused) 2.dp else 1.2.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .focusRequester(focusRequester)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isDelete) Icons.Default.DeleteOutline else Icons.Default.Close,
                contentDescription = text,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(AppSpacing.xxs))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
