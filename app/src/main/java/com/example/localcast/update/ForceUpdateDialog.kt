package com.example.localcast.update

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange

/**
 * Full-screen blocking gate rendered directly in the root activity surface instead of the main
 * application whenever a Force Update is active. Rendering directly inside this full-screen root
 * Box (rather than a nested Dialog window) avoids OEM/Edge-to-Edge dialog-window suppression on
 * real Android phones while remaining 100% non-dismissible with Back completely disabled.
 */
@Composable
fun ForceUpdateBlockingScreen(
    state: UpdateUiState.ForceUpdate,
    isChecking: Boolean,
    urlErrorMessage: String?,
    onUpdateNow: (String) -> Unit,
    onRecheck: () -> Unit
) {
    // Intercept hardware/gesture Back press on the root screen so the gate cannot be bypassed.
    BackHandler(enabled = true) {
        // Intentionally disabled during Force Update.
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBackground, Color(0xFF070B14), DarkBackground)
                )
            )
            .systemBarsPadding()
            .testTag("force_update_blocking_screen"),
        contentAlignment = Alignment.Center
    ) {
        ForceUpdateCardContent(
            isForceUpdate = true,
            config = state.config,
            installedVersion = state.installedVersion,
            isOfflineEnforcement = state.isCachedOfflineEnforcement,
            isChecking = isChecking,
            urlErrorMessage = urlErrorMessage,
            onUpdateNow = { onUpdateNow(state.config.updateUrl) },
            onLater = null,
            onRecheck = onRecheck
        )
    }
}

/**
 * Premium Material 3 Jetpack Compose update dialog supporting optional updates (Update Now + Later)
 * and reusable modal presentation when needed.
 */
@Composable
fun ForceUpdateDialog(
    isForceUpdate: Boolean,
    config: AppUpdateConfig,
    installedVersion: InstalledAppVersion,
    isOfflineEnforcement: Boolean,
    isChecking: Boolean,
    urlErrorMessage: String?,
    onUpdateNow: () -> Unit,
    onLater: (() -> Unit)?,
    onRecheck: (() -> Unit)? = null
) {
    Dialog(
        onDismissRequest = {
            if (!isForceUpdate) {
                onLater?.invoke()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isForceUpdate,
            dismissOnClickOutside = !isForceUpdate,
            usePlatformDefaultWidth = false
        )
    ) {
        if (isForceUpdate) {
            BackHandler(enabled = true) {
                // Prevent dismissing dialog via Android Back button during Force Update.
            }
        }

        ForceUpdateCardContent(
            isForceUpdate = isForceUpdate,
            config = config,
            installedVersion = installedVersion,
            isOfflineEnforcement = isOfflineEnforcement,
            isChecking = isChecking,
            urlErrorMessage = urlErrorMessage,
            onUpdateNow = onUpdateNow,
            onLater = onLater,
            onRecheck = onRecheck
        )
    }
}

@Composable
private fun ForceUpdateCardContent(
    isForceUpdate: Boolean,
    config: AppUpdateConfig,
    installedVersion: InstalledAppVersion,
    isOfflineEnforcement: Boolean,
    isChecking: Boolean,
    urlErrorMessage: String?,
    onUpdateNow: () -> Unit,
    onLater: (() -> Unit)?,
    onRecheck: (() -> Unit)? = null
) {
    val updateButtonFocusRequester = remember { FocusRequester() }

    LaunchedEffect(isForceUpdate, config.latestVersionCode, installedVersion.versionCode) {
        Log.i(
            "LocalCastForceUpdate",
            "ForceUpdate UI VISIBLE | isForceUpdate=$isForceUpdate | " +
                "installed=${installedVersion.versionName}(${installedVersion.versionCode}) | " +
                "latest=${config.latestVersionName}(${config.latestVersionCode}) | " +
                "minSupported=${config.minimumSupportedVersionCode}"
        )
        try {
            updateButtonFocusRequester.requestFocus()
        } catch (_: Exception) {
            // Safe no-op on touch-only devices where initial focus isn't needed.
        }
    }

        val accentGradient = if (isForceUpdate) {
            Brush.horizontalGradient(listOf(CoralWarning, VibrantOrange, ElectricBlue))
        } else {
            Brush.horizontalGradient(listOf(ElectricBlue, CyanAccent))
        }
        val badgeBg = if (isForceUpdate) {
            CoralWarning.copy(alpha = 0.16f)
        } else {
            CyanAccent.copy(alpha = 0.14f)
        }
        val badgeTextColor = if (isForceUpdate) CoralWarning else CyanAccent
        val displayLatestVersion = config.latestVersionName
            .takeIf { it.isNotBlank() }
            ?: if (config.latestVersionCode > 0L) "v${config.latestVersionCode}" else "Latest"
        val formattedLatest = if (displayLatestVersion.startsWith("v", ignoreCase = true)) {
            displayLatestVersion
        } else {
            "v$displayLatestVersion"
        }
        val formattedInstalled = if (installedVersion.versionName.startsWith("v", ignoreCase = true)) {
            installedVersion.versionName
        } else {
            "v${installedVersion.versionName}"
        }
        val messageText = config.updateMessage
            .takeIf { it.isNotBlank() }
            ?: stringResource(R.string.update_default_message)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 440.dp)
                .testTag(if (isForceUpdate) "force_update_dialog" else "optional_update_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            border = BorderStroke(
                width = 1.dp,
                color = if (isForceUpdate) CoralWarning.copy(alpha = 0.45f) else DarkBorder
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top accent bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(accentGradient)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // LocalCast Application Logo
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(DarkSurfaceVariant)
                            .border(
                                width = 2.dp,
                                brush = accentGradient,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_localcast_1794569933578),
                            contentDescription = stringResource(R.string.update_logo_content_description),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Status Pill
                    Surface(
                        color = badgeBg,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, badgeTextColor.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = stringResource(
                                if (isForceUpdate) R.string.update_required_badge
                                else R.string.update_available_badge
                            ),
                            color = badgeTextColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Heading
                    Text(
                        text = stringResource(
                            if (isForceUpdate) R.string.update_force_title
                            else R.string.update_optional_title
                        ),
                        color = TextPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(
                            if (isForceUpdate) R.string.update_force_subtitle
                            else R.string.update_optional_subtitle
                        ),
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Version Comparison Pill Row
                    Surface(
                        color = DarkSurfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.update_current_version_label),
                                    color = TextMuted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formattedInstalled,
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(20.dp)
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.update_latest_version_label),
                                    color = TextMuted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formattedLatest,
                                    color = NeonEmerald,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("update_latest_version_text")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Update Message Box
                    Surface(
                        color = DarkBackground.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.8f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = messageText,
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 21.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("update_message_text")
                        )
                    }

                    // Offline enforcement notice (shown only when network is down on an unsupported version)
                    if (isForceUpdate && isOfflineEnforcement) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = AmberPending.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AmberPending.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = AmberPending,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.update_offline_enforced_notice),
                                    color = AmberPending,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // Inline URL / Browser Error Feedback
                    if (!urlErrorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = CoralWarning.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CoralWarning.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = CoralWarning,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = urlErrorMessage,
                                    color = CoralWarning,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Primary "Update Now" Button
                    Button(
                        onClick = onUpdateNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .focusRequester(updateButtonFocusRequester)
                            .testTag("force_update_now_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.update_now_button),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Secondary "Later" Button — ONLY shown when forceUpdate == false
                    if (!isForceUpdate && onLater != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onLater,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("force_update_later_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DarkBorder)
                        ) {
                            Text(
                                text = stringResource(R.string.update_later_button),
                                color = TextSecondary,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Subtle "Check Again" button on Force Update so user can re-verify immediately
                    if (isForceUpdate && onRecheck != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = onRecheck,
                            enabled = !isChecking,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("force_update_recheck_button")
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = CyanAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.update_checking_label),
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.update_recheck_button),
                                    color = CyanAccent,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
}
