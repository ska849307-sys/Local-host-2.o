package com.example.localcast.ui.tv

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.MainActivity
import com.example.localcast.admin.TvAppHiderManager
import com.example.localcast.admin.TvAppInfo
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvFocusBorder
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Optional Zero-ADB Private TV Home Launcher built into LocalCast.
 * Disabled by default in AndroidManifest.xml and only enabled when the user turns ON
 * "Hide Icons on TV Home (No ADB)" in TV Settings -> App Hide.
 *
 * Completely hides all selected apps from the TV Home UI so they can only be opened inside
 * LocalCast -> Settings -> App Hide, with zero PC or ADB commands required.
 */
class TvPrivateHomeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                TvPrivateHomeScreen(
                    onOpenLocalCast = {
                        val intent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(intent)
                    },
                    onOpenTvSettings = {
                        try {
                            startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {
                            Toast.makeText(this, "Could not open TV Settings", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onExitPrivateHome = {
                        TvAppHiderManager.disablePrivateHome(this)
                        Toast.makeText(this, "Restored default Android TV Home", Toast.LENGTH_SHORT).show()
                        try {
                            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(homeIntent)
                        } catch (_: Exception) {}
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun TvPrivateHomeScreen(
    onOpenLocalCast: () -> Unit,
    onOpenTvSettings: () -> Unit,
    onExitPrivateHome: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshTick by remember { mutableIntStateOf(0) }
    var visibleApps by remember { mutableStateOf<List<TvAppInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var clockText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }

    // Standard TV Home behavior: Back stays on Home screen
    BackHandler(enabled = true) {}

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                TvAppHiderManager.rehideTemporaryAppIfNeeded(context)
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
        while (true) {
            val now = Date()
            clockText = timeFmt.format(now)
            dateText = dateFmt.format(now)
            delay(15_000L)
        }
    }

    LaunchedEffect(refreshTick) {
        isLoading = visibleApps.isEmpty()
        visibleApps = TvAppHiderManager.loadAvailableTvApps(context, includeLocalCast = true)
        isLoading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF070C16), DarkBackground, Color(0xFF05080F))
                )
            )
            .systemBarsPadding()
            .padding(horizontal = 36.dp, vertical = 26.dp)
            .testTag("tv_private_home_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header with Brand, Clock, and Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TV Home",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "$dateText  •  ${visibleApps.size} Apps",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TvPrivateHomeHeaderButton(
                        text = "LocalCast",
                        icon = Icons.Default.Cast,
                        accent = CyanAccent,
                        onClick = onOpenLocalCast,
                        modifier = Modifier.testTag("tv_private_home_open_localcast_btn")
                    )
                    TvPrivateHomeHeaderButton(
                        text = "Settings",
                        icon = Icons.Default.Settings,
                        accent = ElectricBlue,
                        onClick = onOpenTvSettings,
                        modifier = Modifier.testTag("tv_private_home_settings_btn")
                    )
                    TvPrivateHomeHeaderButton(
                        text = "Default TV Home",
                        icon = Icons.Default.ExitToApp,
                        accent = TextSecondary,
                        onClick = onExitPrivateHome,
                        modifier = Modifier.testTag("tv_private_home_exit_btn")
                    )
                    if (clockText.isNotBlank()) {
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Clean Visible Apps Grid (Hidden apps are completely absent from TV Home)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val columns = when {
                    maxWidth >= 960.dp -> 6
                    maxWidth >= 680.dp -> 5
                    else -> 4
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        color = CyanAccent,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("tv_private_home_apps_grid"),
                        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        items(visibleApps, key = { it.packageName }) { app ->
                            TvPrivateHomeAppTile(
                                app = app,
                                isLocalCast = app.packageName == context.packageName,
                                onClick = {
                                    if (app.packageName == context.packageName) {
                                        onOpenLocalCast()
                                    } else {
                                        val ok = TvAppHiderManager.launchVisibleTvApp(context, app.packageName)
                                        if (!ok) {
                                            Toast.makeText(
                                                context,
                                                "Could not open ${app.appName}",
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
    }
}

@Composable
private fun TvPrivateHomeAppTile(
    app: TvAppInfo,
    isLocalCast: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1f,
        animationSpec = spring(stiffness = 440f),
        label = "privateHomeTileScale"
    )
    val cached = remember(app.packageName) { TvAppHiderManager.getCachedIcon(app.packageName) }
    val iconBitmap by produceState<ImageBitmap?>(initialValue = cached, key1 = app.packageName) {
        if (value == null) {
            value = TvAppHiderManager.loadAppIcon(context, app.packageName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(if (isFocused) TvCardFocused else DarkSurfaceCard.copy(alpha = 0.88f))
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusBorder
                    isLocalCast -> CyanAccent.copy(alpha = 0.55f)
                    else -> DarkBorder
                },
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 14.dp)
            .testTag("tv_private_home_tile_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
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
                        .padding(4.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Android,
                    contentDescription = app.appName,
                    tint = NeonEmerald,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = app.appName,
            color = if (isFocused) Color.White else TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TvPrivateHomeHeaderButton(
    text: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.07f else 1f, label = "privateHomeBtnScale")

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(if (isFocused) accent.copy(alpha = 0.28f) else DarkSurfaceCard)
            .border(
                width = if (isFocused) 2.5.dp else 1.dp,
                color = if (isFocused) TvFocusBorder else accent.copy(alpha = 0.5f),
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
            tint = if (isFocused) Color.White else accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            color = if (isFocused) Color.White else accent,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}
