package com.example.localcast.ui.tv

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.localcast.admin.HiddenTvAppRecord
import com.example.localcast.admin.TvAppHiderManager
import com.example.localcast.admin.TvAppInfo
import com.example.localcast.remote.TvBackgroundPermissionManager
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder
import kotlinx.coroutines.launch

@Composable
fun TvAppHideScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val overscan by viewModel.tvOverscanPadding.collectAsState()

    var hiddenApps by remember { mutableStateOf<List<HiddenTvAppRecord>>(emptyList()) }
    var isDeviceOwner by remember { mutableStateOf(TvAppHiderManager.isDeviceOwner(context)) }
    var isDirectBlockOn by remember { mutableStateOf(TvAppHiderManager.isDirectBlockActive(context)) }
    var isPrivateHomeOn by remember { mutableStateOf(TvAppHiderManager.isPrivateHomeDefaultLauncher(context)) }
    var isPrivateHomeEnabled by remember { mutableStateOf(TvAppHiderManager.isPrivateHomeComponentEnabled(context)) }
    var isUnhideMode by remember { mutableStateOf(false) }
    var showAddPicker by remember { mutableStateOf(false) }
    var showDirectHideDialog by remember { mutableStateOf(false) }
    var showAdvancedAdbDialog by remember { mutableStateOf(false) }

    fun refreshState() {
        isDeviceOwner = TvAppHiderManager.isDeviceOwner(context)
        isDirectBlockOn = TvAppHiderManager.isDirectBlockActive(context)
        isPrivateHomeOn = TvAppHiderManager.isPrivateHomeDefaultLauncher(context)
        isPrivateHomeEnabled = TvAppHiderManager.isPrivateHomeComponentEnabled(context)
        hiddenApps = TvAppHiderManager.loadHiddenApps(context)
        if (hiddenApps.isEmpty()) isUnhideMode = false
    }

    LaunchedEffect(Unit) {
        TvAppHiderManager.rehideTemporaryAppIfNeeded(context)
        if (TvAppHiderManager.isDeviceOwner(context)) {
            TvAppHiderManager.syncHiddenAppsWithSystem(context)
        }
        refreshState()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                TvAppHiderManager.rehideTemporaryAppIfNeeded(context)
                refreshState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = showAddPicker || isUnhideMode || showDirectHideDialog || showAdvancedAdbDialog) {
        when {
            showAdvancedAdbDialog -> showAdvancedAdbDialog = false
            showDirectHideDialog -> showDirectHideDialog = false
            showAddPicker -> showAddPicker = false
            isUnhideMode -> isUnhideMode = false
        }
    }

    if (showDirectHideDialog) {
        TvDirectHideOptionsDialog(
            isDirectBlockOn = isDirectBlockOn,
            isPrivateHomeOn = isPrivateHomeOn,
            isPrivateHomeEnabled = isPrivateHomeEnabled,
            isDeviceOwner = isDeviceOwner,
            onEnableDirectBlock = {
                TvBackgroundPermissionManager.openAccessibilitySettings(context)
                Toast.makeText(
                    context,
                    "Turn ON LocalCast in Accessibility to block hidden apps directly!",
                    Toast.LENGTH_LONG
                ).show()
            },
            onEnablePrivateHome = {
                val ok = TvAppHiderManager.enablePrivateHomeAndPrompt(context)
                refreshState()
                if (ok) {
                    Toast.makeText(
                        context,
                        "Select 'LocalCast Private Home' to hide app icons from TV Home!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            onDisablePrivateHome = {
                TvAppHiderManager.disablePrivateHome(context)
                refreshState()
                Toast.makeText(context, "Restored default Android TV Home", Toast.LENGTH_SHORT).show()
            },
            onOpenAdvancedAdb = {
                showDirectHideDialog = false
                showAdvancedAdbDialog = true
            },
            onDismiss = { showDirectHideDialog = false }
        )
    }

    if (showAdvancedAdbDialog) {
        TvSystemHideSetupDialog(
            adbCommand = remember { TvAppHiderManager.getDeviceOwnerAdbCommand(context) },
            isDeviceOwner = isDeviceOwner,
            onVerifyNow = {
                scope.launch {
                    val ownerNow = TvAppHiderManager.isDeviceOwner(context)
                    isDeviceOwner = ownerNow
                    if (ownerNow) {
                        val synced = TvAppHiderManager.syncHiddenAppsWithSystem(context)
                        refreshState()
                        Toast.makeText(
                            context,
                            "TV System Hide Active! $synced app(s) hidden from TV Home.",
                            Toast.LENGTH_LONG
                        ).show()
                        showAdvancedAdbDialog = false
                    } else {
                        Toast.makeText(
                            context,
                            "Device Owner not detected yet. Run the ADB command on your TV once.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            },
            onDismiss = { showAdvancedAdbDialog = false }
        )
    }

    if (showAddPicker) {
        TvPickAppsToHideScreen(
            overscan = overscan,
            onBack = { showAddPicker = false },
            onHideSelected = { selectedApps ->
                scope.launch {
                    val result = TvAppHiderManager.hideApps(context, selectedApps)
                    refreshState()
                    showAddPicker = false
                    when {
                        result.deviceOwnerActive -> {
                            Toast.makeText(
                                context,
                                "${result.systemHiddenCount} app(s) hidden from TV Home",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        result.privateHomeActive -> {
                            Toast.makeText(
                                context,
                                "${result.hiddenCount} app(s) hidden from TV Home!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        result.directBlockActive -> {
                            Toast.makeText(
                                context,
                                "${result.hiddenCount} app(s) hidden & blocked directly on TV!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        else -> {
                            Toast.makeText(
                                context,
                                "${result.hiddenCount} app(s) added — turn ON Direct Hide (no ADB needed)!",
                                Toast.LENGTH_SHORT
                            ).show()
                            showDirectHideDialog = true
                        }
                    }
                }
            }
        )
        return
    }

    // Main Hidden Apps Vault Screen (matches screenshot empty state + bottom-right '+' button)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TvAppHideIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings",
                        onClick = onBack,
                        modifier = Modifier.testTag("tv_app_hide_back_btn")
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "App Hide",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary
                            )
                            if (hiddenApps.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NeonEmerald.copy(alpha = 0.18f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${hiddenApps.size} Hidden",
                                        color = NeonEmerald,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isUnhideMode) {
                                "Unhide Mode: Click any app to restore it back to TV Home"
                            } else if (hiddenApps.isNotEmpty()) {
                                "Click any hidden app to open it privately inside LocalCast"
                            } else {
                                "Hide TV apps from TV Home and open them only here"
                            },
                            color = if (isUnhideMode) AmberPending else TextSecondary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Direct Hide Mode Status Pill (Zero ADB!)
                    val hideModeLabel = when {
                        isDeviceOwner -> "System Hide ON"
                        isPrivateHomeOn && isDirectBlockOn -> "Direct Hide ON"
                        isPrivateHomeOn -> "TV Home Hide ON"
                        isDirectBlockOn -> "Direct Block ON"
                        else -> "Direct Hide Setup"
                    }
                    val hideModeActive = isDeviceOwner || isPrivateHomeOn || isDirectBlockOn
                    TvAppHideActionChip(
                        text = hideModeLabel,
                        icon = if (hideModeActive) Icons.Default.CheckCircle else Icons.Default.Security,
                        accentColor = if (hideModeActive) NeonEmerald else CyanAccent,
                        onClick = { showDirectHideDialog = true },
                        modifier = Modifier.testTag("tv_app_hide_status_chip")
                    )

                    if (hiddenApps.isNotEmpty()) {
                        TvAppHideActionChip(
                            text = if (isUnhideMode) "Done" else "Unhide App",
                            icon = if (isUnhideMode) Icons.Default.Check else Icons.Default.Visibility,
                            accentColor = if (isUnhideMode) NeonEmerald else CyanAccent,
                            onClick = { isUnhideMode = !isUnhideMode },
                            modifier = Modifier.testTag("tv_app_hide_unhide_mode_btn")
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Main Content: Empty State ("No apps") OR Hidden Apps Grid
            if (hiddenApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        EmptyHiddenAppsArtwork(modifier = Modifier.size(116.dp))
                        Text(
                            text = "No apps",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = TextMuted
                        )
                        Text(
                            text = "Press + to select TV apps you want to hide from TV Home",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val columns = when {
                        maxWidth >= 900.dp -> 6
                        maxWidth >= 640.dp -> 5
                        else -> 4
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tv_hidden_apps_grid"),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 96.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(hiddenApps, key = { it.packageName }) { record ->
                            TvHiddenAppCard(
                                record = record,
                                isUnhideMode = isUnhideMode,
                                isDirectBlockOn = isDirectBlockOn,
                                isPrivateHomeOn = isPrivateHomeOn,
                                onClick = {
                                    if (isUnhideMode) {
                                        scope.launch {
                                            TvAppHiderManager.unhideApp(context, record.packageName)
                                            refreshState()
                                            Toast.makeText(
                                                context,
                                                "${record.appName} restored to TV Home",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } else {
                                        val ok = TvAppHiderManager.launchHiddenApp(context, record.packageName)
                                        if (!ok) {
                                            Toast.makeText(
                                                context,
                                                "Could not open ${record.appName}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom-Right '+' Floating Action Button (matching screenshot)
        TvAppHidePlusFab(
            onClick = {
                isUnhideMode = false
                showAddPicker = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .testTag("tv_app_hide_add_fab")
        )
    }
}

@Composable
private fun TvPickAppsToHideScreen(
    overscan: Int,
    onBack: () -> Unit,
    onHideSelected: (List<TvAppInfo>) -> Unit
) {
    val context = LocalContext.current
    var allApps by remember { mutableStateOf<List<TvAppInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showSystemApps by remember { mutableStateOf(false) }
    val selectedMap = remember { mutableStateMapOf<String, TvAppInfo>() }

    LaunchedEffect(Unit) {
        isLoading = true
        allApps = TvAppHiderManager.loadAvailableTvApps(context)
        isLoading = false
    }

    val userAppsCount = remember(allApps) { allApps.count { !it.isSystemApp } }
    val visibleApps = remember(allApps, showSystemApps) {
        if (showSystemApps) allApps else allApps.filter { !it.isSystemApp }
    }
    val selectedList = selectedMap.values.toList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        // Picker Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TvAppHideIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    modifier = Modifier.testTag("tv_pick_hide_back_btn")
                )
                Column {
                    Text(
                        text = "Select Apps to Hide",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = if (selectedList.isNotEmpty()) {
                            "${selectedList.size} app(s) selected • Click Hide to hide from TV"
                        } else {
                            "${visibleApps.size} TV apps • Click apps to select"
                        },
                        color = if (selectedList.isNotEmpty()) NeonEmerald else TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TvAppHideActionChip(
                    text = "My Apps ($userAppsCount)",
                    icon = Icons.Default.Android,
                    accentColor = if (!showSystemApps) NeonEmerald else TextSecondary,
                    isSelected = !showSystemApps,
                    onClick = { showSystemApps = false },
                    modifier = Modifier.testTag("tv_pick_hide_my_apps_chip")
                )
                TvAppHideActionChip(
                    text = "All Apps (${allApps.size})",
                    icon = Icons.Default.Android,
                    accentColor = if (showSystemApps) CyanAccent else TextSecondary,
                    isSelected = showSystemApps,
                    onClick = { showSystemApps = true },
                    modifier = Modifier.testTag("tv_pick_hide_all_apps_chip")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Vertical App Icon Grid
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val columns = when {
                maxWidth >= 900.dp -> 6
                maxWidth >= 640.dp -> 5
                else -> 4
            }

            when {
                isLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = NeonEmerald)
                        Text("Loading TV apps...", color = TextSecondary)
                    }
                }

                visibleApps.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EmptyHiddenAppsArtwork(modifier = Modifier.size(96.dp))
                        Text("No apps found", color = TextMuted, style = MaterialTheme.typography.titleMedium)
                        if (!showSystemApps && allApps.isNotEmpty()) {
                            TvAppHideActionChip(
                                text = "Show All Apps (${allApps.size})",
                                icon = Icons.Default.Refresh,
                                accentColor = CyanAccent,
                                onClick = { showSystemApps = true }
                            )
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tv_pick_hide_apps_grid"),
                        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(visibleApps, key = { it.packageName }) { app ->
                            val isSelected = selectedMap.containsKey(app.packageName)
                            TvSelectableAppTile(
                                app = app,
                                isSelected = isSelected,
                                onToggle = {
                                    if (isSelected) {
                                        selectedMap.remove(app.packageName)
                                    } else {
                                        selectedMap[app.packageName] = app
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Hide Action Bar
        Spacer(Modifier.height(10.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (selectedList.isNotEmpty()) NeonEmerald.copy(alpha = 0.6f) else DarkBorder,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = if (selectedList.isNotEmpty()) NeonEmerald else TextMuted
                    )
                    Text(
                        text = if (selectedList.isNotEmpty()) {
                            "${selectedList.size} app${if (selectedList.size > 1) "s" else ""} selected to hide"
                        } else {
                            "Select one or more apps above, then click Hide"
                        },
                        color = if (selectedList.isNotEmpty()) TextPrimary else TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvButton(
                        text = "Cancel",
                        onClick = onBack,
                        isPrimary = false
                    )
                    if (selectedList.isNotEmpty()) {
                        TvAppHidePrimaryHideButton(
                            text = "Hide (${selectedList.size})",
                            onClick = { onHideSelected(selectedList) },
                            modifier = Modifier.testTag("tv_confirm_hide_apps_btn")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvHiddenAppCard(
    record: HiddenTvAppRecord,
    isUnhideMode: Boolean,
    isDirectBlockOn: Boolean,
    isPrivateHomeOn: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = spring(stiffness = 420f),
        label = "hiddenAppScale"
    )
    val cachedIcon = remember(record.packageName) { TvAppHiderManager.getCachedIcon(record.packageName) }
    val iconBitmap by produceState<ImageBitmap?>(initialValue = cachedIcon, key1 = record.packageName) {
        if (value == null) {
            value = TvAppHiderManager.loadAppIcon(context, record.packageName)
        }
    }

    val borderColor = when {
        isFocused && isUnhideMode -> CoralWarning
        isFocused -> TvFocusBorder
        isUnhideMode -> CoralWarning.copy(alpha = 0.65f)
        else -> DarkBorder
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(if (isFocused) TvCardFocused else DarkSurfaceCard)
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 14.dp)
            .testTag("tv_hidden_app_card_${record.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val bmp = iconBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = record.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = record.appName,
                        tint = NeonEmerald,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // Corner lock or unhide badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isUnhideMode) CoralWarning else NeonEmerald)
                    .border(2.dp, DarkBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnhideMode) Icons.Default.Visibility else Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = record.appName,
            color = if (isFocused) Color.White else TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = when {
                isUnhideMode -> "Click to Unhide"
                record.isSystemHidden || isPrivateHomeOn -> "Hidden from TV"
                isDirectBlockOn -> "Blocked on TV"
                else -> "Open Privately"
            },
            color = when {
                isUnhideMode -> CoralWarning
                record.isSystemHidden || isPrivateHomeOn -> NeonEmerald
                isDirectBlockOn -> CyanAccent
                else -> TextSecondary
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TvSelectableAppTile(
    app: TvAppInfo,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else if (isSelected) 0.98f else 1f,
        animationSpec = spring(stiffness = 460f),
        label = "selectableAppScale"
    )
    val cachedIcon = remember(app.packageName) { TvAppHiderManager.getCachedIcon(app.packageName) }
    val iconBitmap by produceState<ImageBitmap?>(initialValue = cachedIcon, key1 = app.packageName) {
        if (value == null) {
            value = TvAppHiderManager.loadAppIcon(context, app.packageName)
        }
    }

    val borderColor = when {
        isFocused -> TvFocusBorder
        isSelected -> NeonEmerald
        else -> DarkBorder.copy(alpha = 0.7f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    isSelected -> NeonEmerald.copy(alpha = 0.16f)
                    isFocused -> TvCardFocused
                    else -> DarkSurfaceCard.copy(alpha = 0.85f)
                }
            )
            .border(
                width = if (isFocused) 3.dp else if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onToggle
            )
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .testTag("tv_pick_hide_app_tile_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val bmp = iconBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = app.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                            .clip(RoundedCornerShape(11.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = app.appName,
                        tint = NeonEmerald,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = isSelected,
                enter = scaleIn(animationSpec = spring(stiffness = 600f)),
                exit = scaleOut(animationSpec = spring(stiffness = 600f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(NeonEmerald)
                        .border(2.dp, DarkBackground, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.Black,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = app.appName,
            color = if (isFocused || isSelected) Color.White else TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Custom empty-state 4-square tilted app icon silhouette matching the user's reference screenshot.
 */
@Composable
private fun EmptyHiddenAppsArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tile = w * 0.28f
        val gap = w * 0.055f
        val radius = CornerRadius(w * 0.045f, w * 0.045f)
        val dimColor = Color(0xFF2B3242)
        val accentColor = Color(0xFF3E485E)

        // Subtle tilted backdrop diamond
        rotate(degrees = -18f, pivot = Offset(w * 0.44f, h * 0.54f)) {
            drawRoundRect(
                color = dimColor.copy(alpha = 0.65f),
                topLeft = Offset(w * 0.17f, h * 0.25f),
                size = Size(w * 0.52f, h * 0.52f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
        }

        // Accent dots
        drawCircle(color = dimColor, radius = w * 0.065f, center = Offset(w * 0.16f, h * 0.27f))
        drawCircle(color = dimColor, radius = w * 0.032f, center = Offset(w * 0.87f, h * 0.54f))

        val startX = w * 0.24f
        val startY = h * 0.24f

        // Top-left square
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(startX, startY),
            size = Size(tile, tile),
            cornerRadius = radius
        )
        // Bottom-left square
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(startX, startY + tile + gap),
            size = Size(tile, tile),
            cornerRadius = radius
        )
        // Bottom-right square
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(startX + tile + gap, startY + tile + gap),
            size = Size(tile, tile),
            cornerRadius = radius
        )
        // Top-right tilted diamond square
        val topRightCenter = Offset(startX + tile + gap + tile / 2f, startY + tile / 2f)
        rotate(degrees = 45f, pivot = topRightCenter) {
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(topRightCenter.x - tile * 0.42f, topRightCenter.y - tile * 0.42f),
                size = Size(tile * 0.84f, tile * 0.84f),
                cornerRadius = radius
            )
        }
    }
}

@Composable
private fun TvAppHidePlusFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.14f else 1f,
        animationSpec = spring(stiffness = 450f),
        label = "fabScale"
    )

    Box(
        modifier = modifier
            .size(64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(if (isFocused) NeonEmerald else DarkSurfaceCard)
            .border(
                width = if (isFocused) 3.dp else 1.5.dp,
                color = if (isFocused) Color.White else NeonEmerald.copy(alpha = 0.7f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add app to hide",
            tint = if (isFocused) Color.Black else NeonEmerald,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun TvAppHideIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.1f else 1f, label = "iconBtnScale")

    Box(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(if (isFocused) ElectricBlue else DarkSurfaceCard)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) TvFocusBorder else DarkBorder,
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun TvAppHideActionChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.07f else 1f, label = "chipScale")

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    isFocused -> accentColor.copy(alpha = 0.28f)
                    isSelected -> accentColor.copy(alpha = 0.18f)
                    else -> DarkSurfaceCard
                }
            )
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) TvFocusBorder else accentColor.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isFocused) Color.White else accentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            color = if (isFocused) Color.White else accentColor,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun TvAppHidePrimaryHideButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.07f else 1f, label = "hidePrimaryScale")

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(NeonEmerald)
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) Color.White else NeonEmerald,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.VisibilityOff,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            color = Color.Black,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun TvDirectHideOptionsDialog(
    isDirectBlockOn: Boolean,
    isPrivateHomeOn: Boolean,
    isPrivateHomeEnabled: Boolean,
    isDeviceOwner: Boolean,
    onEnableDirectBlock: () -> Unit,
    onEnablePrivateHome: () -> Unit,
    onDisablePrivateHome: () -> Unit,
    onOpenAdvancedAdb: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(0.92f)
                .border(
                    width = 1.5.dp,
                    color = if (isDirectBlockOn || isPrivateHomeOn || isDeviceOwner) NeonEmerald else CyanAccent.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Direct TV App Hide (No ADB / No PC)",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Hide & lock TV apps directly with your remote — no commands required.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                // Option 1: Direct App Block (Zero ADB — works right on stock TV Home!)
                TvDirectHideOptionCard(
                    title = "1. Direct App Block (1-Click)",
                    subtitle = if (isDirectBlockOn) {
                        "ACTIVE: Hidden apps are blocked from opening on TV Home and only open inside LocalCast."
                    } else {
                        "Turn ON LocalCast Accessibility once on TV. Hidden apps cannot be opened from TV Home — only from LocalCast!"
                    },
                    icon = Icons.Default.Lock,
                    isActive = isDirectBlockOn,
                    actionText = if (isDirectBlockOn) "Active ✓" else "Turn ON",
                    onClick = onEnableDirectBlock,
                    modifier = Modifier.testTag("tv_direct_hide_block_btn")
                )

                // Option 2: Direct Hide Icons from TV Home (Zero ADB Private TV Home Launcher)
                TvDirectHideOptionCard(
                    title = "2. Hide Icons from TV Home (No ADB)",
                    subtitle = if (isPrivateHomeOn) {
                        "ACTIVE: LocalCast Private TV Home is active — hidden app icons are completely invisible on TV Home."
                    } else {
                        "Use LocalCast's clean Private TV Home screen so hidden app icons disappear completely from TV Home."
                    },
                    icon = Icons.Default.Home,
                    isActive = isPrivateHomeOn,
                    actionText = if (isPrivateHomeOn || isPrivateHomeEnabled) "Switch Back" else "Enable Home",
                    onClick = {
                        if (isPrivateHomeOn || isPrivateHomeEnabled) {
                            onDisablePrivateHome()
                        } else {
                            onEnablePrivateHome()
                        }
                    },
                    modifier = Modifier.testTag("tv_direct_hide_home_btn")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Optional Advanced ADB option tucked quietly for power users
                    TvButton(
                        text = if (isDeviceOwner) "ADB System Hide ON" else "Advanced (ADB)",
                        icon = Icons.Default.Terminal,
                        onClick = onOpenAdvancedAdb,
                        isPrimary = false
                    )

                    TvButton(
                        text = "Done",
                        icon = Icons.Default.Check,
                        onClick = onDismiss,
                        isPrimary = true
                    )
                }
            }
        }
    }
}

@Composable
private fun TvDirectHideOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    actionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.02f else 1f, label = "directOptScale")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    isFocused -> TvCardFocused
                    isActive -> NeonEmerald.copy(alpha = 0.12f)
                    else -> DarkSurfaceCard
                }
            )
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusBorder
                    isActive -> NeonEmerald.copy(alpha = 0.65f)
                    else -> DarkBorder
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isActive) NeonEmerald.copy(alpha = 0.2f) else ElectricBlue.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isActive) Icons.Default.CheckCircle else icon,
                contentDescription = null,
                tint = if (isActive) NeonEmerald else CyanAccent,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (isActive) NeonEmerald else ElectricBlue)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = actionText,
                color = if (isActive) Color.Black else Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun TvSystemHideSetupDialog(
    adbCommand: String,
    isDeviceOwner: Boolean,
    onVerifyNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(0.9f)
                .border(
                    width = 1.5.dp,
                    color = if (isDeviceOwner) NeonEmerald else AmberPending.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isDeviceOwner) Icons.Default.CheckCircle else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isDeviceOwner) NeonEmerald else AmberPending,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = if (isDeviceOwner) "Advanced ADB Hide Active" else "Advanced: Stock Launcher ADB Setup (Optional)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                }

                if (isDeviceOwner) {
                    Text(
                        text = "LocalCast has official Android TV Device Owner permission. Hidden apps completely vanish from the stock Android TV / Google TV launcher too.",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    Text(
                        text = "Optional for power users who want hidden icons removed from the stock Google TV launcher without using LocalCast Private Home:",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkBackground)
                            .border(1.dp, CyanAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = adbCommand,
                            color = CyanAccent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "1. Turn on USB/Network Debugging in TV Developer Options.\n2. Run the command above once (temporarily remove TV Google accounts if Android asks, then sign back in).\n3. Click 'Verify & Apply Hide' below.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    if (!isDeviceOwner) {
                        TvButton(
                            text = "Copy Command",
                            icon = Icons.Default.ContentCopy,
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("LocalCast ADB", adbCommand))
                                Toast.makeText(context, "ADB command copied", Toast.LENGTH_SHORT).show()
                            },
                            isPrimary = false
                        )
                        TvButton(
                            text = "Verify & Apply Hide",
                            icon = Icons.Default.CheckCircle,
                            onClick = onVerifyNow,
                            isPrimary = true
                        )
                    }
                    TvButton(
                        text = "Close",
                        onClick = onDismiss,
                        isPrimary = isDeviceOwner
                    )
                }
            }
        }
    }
}
