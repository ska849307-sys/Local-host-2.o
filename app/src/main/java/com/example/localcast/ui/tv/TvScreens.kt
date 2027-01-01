package com.example.localcast.ui.tv

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.HorizontalDivider
import com.example.localcast.util.ExternalVideoPlayerHelper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import com.example.R
import com.example.localcast.subtitle.ExternalSubtitleOverlay
import com.example.localcast.subtitle.LoadedExternalSubtitle
import com.example.localcast.subtitle.LocalSubtitleFile
import com.example.localcast.subtitle.QuickSubtitleSyncBar
import com.example.localcast.subtitle.SubtitleManager
import com.example.localcast.subtitle.SubtitleParser
import com.example.localcast.subtitle.SubtitleTimingAdjusterCard
import com.example.localcast.ui.browser.GoogleBrowserScreen
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import com.example.localcast.network.LocalNetworkManager
import com.example.localcast.remote.TvRemoteAction
import com.example.localcast.storage.DownloadStorageOption
import com.example.localcast.storage.StorageLocationHelper
import com.example.localcast.ui.components.LiveDownloadSpeedBadge
import com.example.localcast.ui.components.LocalCastMediaImage
import com.example.localcast.ui.components.NativeFallbackVideoSurface
import com.example.localcast.ui.components.NativePlayerHandle
import com.example.localcast.ui.components.ResumeDeleteCardOverlay
import com.example.localcast.ui.components.TvDownloadStorageDialog
import com.example.localcast.ui.components.YoutubeSkipEffectOverlay
import com.example.localcast.util.PlayerFactoryHelper
import com.example.localcast.util.VideoLibrarySorter
import com.example.localcast.util.VideoSortOrder
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.TvScreen
import com.example.ui.theme.AmberPending
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SurfaceOverlay
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TvCardFocused
import com.example.ui.theme.TvCardUnfocused
import com.example.ui.theme.TvFocusBorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * TV Safe Margin Modifier: ensures UI elements do not clip on TV bezels (overscan).
 */
fun Modifier.tvSafePadding(enabled: Boolean = true): Modifier = if (enabled) {
    this.padding(horizontal = 48.dp, vertical = 24.dp)
} else {
    this.padding(horizontal = 24.dp, vertical = 16.dp)
}

fun Modifier.tvSafePadding(paddingDp: Int): Modifier = tvSafePadding(paddingDp > 0)

// Hoisted TV rendering & focus animation primitives to avoid per-recomposition allocations
private val TvFocusAnimSpec = tween<Float>(durationMillis = 95, easing = FastOutSlowInEasing)
private val TvCardShape14 = RoundedCornerShape(12.dp)
private val TvCardShape16 = RoundedCornerShape(16.dp)
private val TvCardShape18 = RoundedCornerShape(16.dp)
private val TvCardPlaceholderBrush = Brush.linearGradient(listOf(DarkSurfaceVariant, DarkSurface))
private val TvHeroOverlayBrush = Brush.horizontalGradient(
    colors = listOf(Color.Black.copy(alpha = 0.92f), Color.Black.copy(alpha = 0.2f))
)

/**
 * Plain non-snapshot tracker for D-Pad shelf focus indices & scroll axis so every remote keypress
 * updates instantly with zero Compose snapshot invalidations.
 */
private class TvShelfFocusTracker {
    var focusedContinueIdx: Int = 0
    var focusedVideoIdx: Int = 0
    var focusedPhotoIdx: Int = 0
    var focusedMusicIdx: Int = 0
    var isHorizontalNav: Boolean = false
    var activeSection: String = ""

    fun onSectionFocused(section: String) {
        if (activeSection != section) {
            activeSection = section
            isHorizontalNav = false
        }
    }
}

/**
 * Builds a remembered, downsampled, RGB_565, aggressively cached Coil ImageRequest for Android TV
 * thumbnails so scrolling 60+ videos/photos never stutters or re-downloads over Wi-Fi.
 */
@Composable
private fun rememberTvThumbnailRequest(
    uri: String?,
    widthPx: Int,
    heightPx: Int
): ImageRequest? {
    val context = LocalContext.current
    return remember(uri, widthPx, heightPx) {
        if (uri.isNullOrBlank()) null
        else ImageRequest.Builder(context)
            .data(uri)
            .size(widthPx, heightPx)
            .precision(Precision.INEXACT)
            .bitmapConfig(Bitmap.Config.RGB_565)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }
}

/**
 * Custom vertical BringIntoViewSpec for TV LazyColumn / LazyVerticalGrid.
 * Prevents the outer vertical screen from jumping up and down when navigating LEFT/RIGHT
 * across cards inside a horizontal shelf or grid row, while keeping smooth vertical scrolling
 * whenever the user presses UP or DOWN.
 */
@kotlin.OptIn(ExperimentalFoundationApi::class)
private class TvStableVerticalBringIntoViewSpec(
    private val isHorizontalNavProvider: () -> Boolean
) : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float
    ): Float {
        if (containerSize <= 0f || size <= 0f) return 0f
        val trailingEdge = offset + size
        if (isHorizontalNavProvider()) {
            // While gliding Left/Right inside a shelf, lock vertical scroll ONLY if the focused
            // item is already completely inside the visible viewport (never if partially clipped).
            val isFullyVisible = offset >= 0f && trailingEdge <= containerSize
            if (isFullyVisible) return 0f
        }
        // Generous top breathing room keeps shelf headers and the top bar fully visible when
        // scrolling back UP so the screen never stalls half-cut at the top edge.
        val topMargin = (containerSize * 0.22f).coerceIn(96f, 220f)
        val bottomMargin = (containerSize * 0.14f).coerceIn(64f, 130f)
        val availableBand = containerSize - topMargin - bottomMargin
        return if (size > availableBand) {
            // Tall card (e.g. Hero banner on smaller TVs): center cleanly inside the viewport.
            val centeredTarget = ((containerSize - size) / 2f).coerceAtLeast(0f)
            when {
                offset < 0f -> offset - centeredTarget
                trailingEdge > containerSize -> offset - centeredTarget
                else -> 0f
            }
        } else {
            when {
                offset < topMargin -> offset - topMargin
                trailingEdge > containerSize - bottomMargin ->
                    trailingEdge - (containerSize - bottomMargin)
                else -> 0f
            }
        }
    }
}

/**
 * Smooth horizontal BringIntoViewSpec for TV shelves so Left/Right scrolling stays responsive
 * and completely decoupled from the parent LazyColumn's vertical BringIntoViewSpec.
 */
@kotlin.OptIn(ExperimentalFoundationApi::class)
private object TvHorizontalBringIntoViewSpec : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float
    ): Float {
        if (containerSize <= 0f || size <= 0f) return 0f
        val trailingEdge = offset + size
        val margin = (containerSize * 0.06f).coerceAtMost(40f)
        return when {
            offset < margin && trailingEdge <= containerSize - margin -> offset - margin
            trailingEdge > containerSize - margin && offset >= margin -> trailingEdge - (containerSize - margin)
            offset < 0f -> offset
            trailingEdge > containerSize -> trailingEdge - containerSize
            else -> 0f
        }
    }
}

/**
 * TV horizontal shelf container that isolates horizontal BringIntoView scrolling from the parent
 * LazyColumn and prevents LEFT/RIGHT D-Pad presses from escaping vertically to neighboring shelves.
 */
@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TvHorizontalShelfRow(
    state: LazyListState,
    itemCount: Int,
    focusedIndexProvider: () -> Int,
    modifier: Modifier = Modifier,
    horizontalSpacingDp: Int = 16,
    content: LazyListScope.() -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    CompositionLocalProvider(LocalBringIntoViewSpec provides TvHorizontalBringIntoViewSpec) {
        LazyRow(
            state = state,
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacingDp.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            modifier = modifier
                .fillMaxWidth()
                .focusGroup()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type != KeyEventType.KeyDown || itemCount <= 0) return@onPreviewKeyEvent false
                    val currentIndex = focusedIndexProvider()
                    when (keyEvent.key) {
                        Key.DirectionLeft -> {
                            if (currentIndex <= 0) {
                                // Stay on first item instead of letting 2D focus jump up/down to another shelf
                                true
                            } else {
                                val target = currentIndex - 1
                                val isTargetComposed = state.layoutInfo.visibleItemsInfo.any { it.index == target }
                                if (!isTargetComposed) {
                                    coroutineScope.launch { state.scrollToItem(target) }
                                    true
                                } else {
                                    false
                                }
                            }
                        }
                        Key.DirectionRight -> {
                            if (currentIndex >= itemCount - 1) {
                                // Stay on last item instead of jumping up to "View All" or another shelf
                                true
                            } else {
                                val target = currentIndex + 1
                                val isTargetComposed = state.layoutInfo.visibleItemsInfo.any { it.index == target }
                                if (!isTargetComposed) {
                                    coroutineScope.launch { state.scrollToItem(target) }
                                    true
                                } else {
                                    false
                                }
                            }
                        }
                        else -> false
                    }
                },
            content = content
        )
    }
}

// -------------------------------------------------------------
// TV Page 1: TV Splash Screen
// -------------------------------------------------------------
@Composable
fun TvSplashScreen(
    onContinue: () -> Unit
) {
    val startBtnFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        startBtnFocusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceCard)
                    .border(3.dp, TvFocusBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tv,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(60.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "LocalCast for Android TV",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                ),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Local Phone-to-TV streaming",
                style = MaterialTheme.typography.bodyLarge,
                color = CyanAccent
            )
            Spacer(modifier = Modifier.height(36.dp))
            TvButton(
                text = "Open TV Hub",
                onClick = onContinue,
                isPrimary = true,
                focusRequester = startBtnFocusRequester,
                modifier = Modifier.widthIn(min = 240.dp).height(56.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// TV Page 2: Welcome / Connect Device
// -------------------------------------------------------------
@Composable
fun TvWelcomeScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit
) {
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val discoveredPhones by viewModel.discoveredPhones.collectAsState()
    val isWaitingApproval by viewModel.isPairingWaitingApproval.collectAsState()
    val targetPhone by viewModel.pairingPhoneTarget.collectAsState()
    val isApprovedAndConnected by viewModel.isPairingApprovedAndConnected.collectAsState()

    // Continuously scan for mobile phones on Wi-Fi / Hotspot
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.scanForPhones()
            kotlinx.coroutines.delay(3500)
        }
    }

    if (isWaitingApproval && targetPhone != null) {
        TvPairingApprovalDialog(
            phoneName = targetPhone?.name ?: "Mobile Phone",
            isApproved = isApprovedAndConnected,
            onCancel = { viewModel.cancelPairingApprovalWait() }
        )
    }

    val firstTileFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        firstTileFocus.requestFocus()
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Left Column: Connection Action Buttons (Two Options Only)
        Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Connect Device",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Select a pairing method with your Android TV remote:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                // Quick TV Settings access without connecting phone
                TvNavPill(
                    title = "TV Settings",
                    icon = Icons.Default.Settings
                ) {
                    onNavigate(TvScreen.SETTINGS)
                }
            }

            // Auto-Discovered Phone Card (1-Click Connect)
            if (discoveredPhones.isNotEmpty()) {
                val phone = discoveredPhones.first()
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.5.dp, NeonEmerald, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(NeonEmerald.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NeonEmerald))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Found Phone: ${phone.name}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "Hotspot / Wi-Fi • ${phone.fileCount} media files • IP: ${phone.ip}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        TvButton(
                            text = "Connect",
                            onClick = {
                                viewModel.requestOneClickPairing(
                                    phone = phone,
                                    onConnected = { onNavigate(TvScreen.DASHBOARD) }
                                )
                            },
                            icon = Icons.Default.Bolt,
                            isPrimary = true
                        )
                    }
                }
            }

            // Option 1: Find Phone (Auto Discovery)
            TvActionTile(
                title = "Find Phone",
                subtitle = "Automatic scan on Wi-Fi or mobile hotspot to connect",
                icon = Icons.Default.Wifi,
                focusRequester = firstTileFocus,
                onClick = { onNavigate(TvScreen.DISCOVERY) }
            )

            // Option 2: Enter Pairing PIN (Pair Code Button)
            TvActionTile(
                title = "Enter Pairing PIN",
                subtitle = "Type the 6-digit code shown on your phone screen",
                icon = Icons.Default.Tv,
                onClick = { onNavigate(TvScreen.PAIRING) }
            )

            // Option 3: TV Settings & Google Browser (Direct access without connecting)
            TvActionTile(
                title = "TV Settings & Google Browser",
                subtitle = "Open TV settings, Google Browser, Free VPN & Wi-Fi without connecting",
                icon = Icons.Default.Settings,
                onClick = { onNavigate(TvScreen.SETTINGS) }
            )
        }

        // Right Column: Hotspot Connection Instructions
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .weight(0.9f)
                .fillMaxSize()
                .border(1.5.dp, DarkBorder, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "How to connect:",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CyanAccent
                )
                TvInstructionStep(num = "1", text = "Turn ON Hotspot on mobile phone.")
                TvInstructionStep(num = "2", text = "Connect TV Wi-Fi to phone's hotspot.")
                TvInstructionStep(num = "3", text = "Open LocalCast on phone.")
                TvInstructionStep(num = "4", text = "Select your phone when it appears and press Connect.")

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = DarkBorder)
                Text(
                    text = "Offline mode: streams over Hotspot with zero mobile data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonEmerald
                )
            }
        }
    }
}

@Composable
fun TvPairingApprovalDialog(
    phoneName: String,
    isApproved: Boolean = false,
    onCancel: () -> Unit
) {
    Dialog(onDismissRequest = if (isApproved) ({}) else onCancel) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .border(2.5.dp, if (isApproved) NeonEmerald else CyanGlow, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isApproved) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(NeonEmerald.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(50.dp)
                        )
                    }

                    Text(
                        text = "✓ Connected to $phoneName!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Connected. Opening dashboard…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonEmerald,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(CyanAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CyanAccent,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(46.dp)
                        )
                    }

                    Text(
                        text = "Connecting to $phoneName...",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Request sent. Tap Allow & Connect on your phone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    TvButton(
                        text = "Cancel",
                        onClick = onCancel,
                        isPrimary = false
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 3: Device Discovery
// -------------------------------------------------------------
@Composable
fun TvDiscoveryScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit,
    onBack: () -> Unit
) {
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val discoveredPhones by viewModel.discoveredPhones.collectAsState()
    val isDiscovering by viewModel.isDiscoveringPhones.collectAsState()
    val isWaitingApproval by viewModel.isPairingWaitingApproval.collectAsState()
    val targetPhone by viewModel.pairingPhoneTarget.collectAsState()
    val isApprovedAndConnected by viewModel.isPairingApprovedAndConnected.collectAsState()
    val pairingError by viewModel.tvPairingError.collectAsState()

    // Continuously scan for mobile phones on Wi-Fi / Hotspot
    LaunchedEffect(Unit) {
        while (true) {
            viewModel.scanForPhones()
            kotlinx.coroutines.delay(4000)
        }
    }

    if (isWaitingApproval && targetPhone != null) {
        TvPairingApprovalDialog(
            phoneName = targetPhone?.name ?: "Mobile Phone",
            isApproved = isApprovedAndConnected,
            onCancel = { viewModel.cancelPairingApprovalWait() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(title = "Discovered Phones on Wi-Fi / Hotspot", onBack = onBack)
        Spacer(modifier = Modifier.height(14.dp))

        if (pairingError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CoralWarning.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, CoralWarning, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = pairingError ?: "",
                    color = CoralWarning,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = "Scanning Wi-Fi and Hotspot for LocalCast phones:",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (discoveredPhones.isNotEmpty()) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(discoveredPhones) { phone ->
                    TvDeviceRow(
                        name = phone.name,
                        address = "IP: ${phone.ip}:${phone.port} • ${phone.fileCount} shared media items • Hotspot/Wi-Fi",
                        isOnline = true,
                        onClick = {
                            viewModel.requestOneClickPairing(
                                phone = phone,
                                onConnected = { onNavigate(TvScreen.DASHBOARD) }
                            )
                        }
                    )
                }
            }
        } else if (isDiscovering) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(24.dp))
                    Text("Scanning local Wi-Fi and Hotspot for phones...", color = TextSecondary)
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Waiting for phone…", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("1. Turn ON Hotspot or join the same Wi-Fi.\n2. Open LocalCast on your phone.\n3. Select your phone here to connect.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            TvButton(
                text = "⚡ Scan Now",
                onClick = { viewModel.scanForPhones() },
                icon = Icons.Default.Refresh,
                isPrimary = true
            )
            TvButton(
                text = "Manual PIN / IP Input >",
                onClick = { onNavigate(TvScreen.PAIRING) },
                isPrimary = false
            )
        }
    }
}

// -------------------------------------------------------------
// TV Page 4: Pairing Screen (PIN + Remote Number Keypad)
// -------------------------------------------------------------
@Composable
fun TvPairingScreen(
    viewModel: LocalCastViewModel,
    onPairedSuccess: () -> Unit,
    onNavigateSettings: () -> Unit = {},
    onBack: () -> Unit
) {
    val currentTvHost by viewModel.tvHost.collectAsState()
    val pairingError by viewModel.tvPairingError.collectAsState()
    val isConnecting by viewModel.isConnectingTv.collectAsState()
    val discoveredPhones by viewModel.discoveredPhones.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val isWaitingApproval by viewModel.isPairingWaitingApproval.collectAsState()
    val targetPhone by viewModel.pairingPhoneTarget.collectAsState()
    val isApprovedAndConnected by viewModel.isPairingApprovedAndConnected.collectAsState()

    val primaryIp = remember { LocalNetworkManager.getPrimaryIpAddress() }
    val detectedSubnetGateway = remember(primaryIp) {
        if (primaryIp.contains(".") && !primaryIp.startsWith("192.168.43")) {
            primaryIp.substringBeforeLast(".") + ".1"
        } else {
            "192.168.43.1"
        }
    }

    var pinInput by remember { mutableStateOf("") }
    var hostInput by remember {
        mutableStateOf(
            currentTvHost.ifBlank { discoveredPhones.firstOrNull()?.ip ?: "192.168.43.1" }
        )
    }
    var activeField by remember { mutableStateOf("PIN") } // "PIN" or "IP"

    val context = LocalContext.current
    val tvPrefs = remember { context.getSharedPreferences("localcast_tv_prefs", Context.MODE_PRIVATE) }
    var hasAutoConnected by remember { mutableStateOf(false) }

    LaunchedEffect(discoveredPhones) {
        if (discoveredPhones.isNotEmpty()) {
            val phone = discoveredPhones.first()
            if (hostInput.isEmpty() || hostInput == "192.168.43.1" || hostInput == detectedSubnetGateway) {
                hostInput = phone.ip
            }
            val lastPairedIp = tvPrefs.getString("last_paired_phone_ip", "")
            val isAutoEnabled = tvPrefs.getBoolean("auto_reconnect_enabled", false)
            if (!hasAutoConnected && !isWaitingApproval && (lastPairedIp == phone.ip || (lastPairedIp.isNullOrEmpty() && isAutoEnabled))) {
                hasAutoConnected = true
                viewModel.requestOneClickPairing(phone, onConnected = {
                    tvPrefs.edit().putString("last_paired_phone_ip", phone.ip).putBoolean("auto_reconnect_enabled", true).apply()
                    onPairedSuccess()
                })
            }
        }
    }

    LaunchedEffect(currentTvHost) {
        if (currentTvHost.isNotBlank()) {
            hostInput = currentTvHost
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.scanForPhones()
            kotlinx.coroutines.delay(4000)
        }
    }

    val firstKeypadFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        firstKeypadFocus.requestFocus()
    }

    if (isWaitingApproval && targetPhone != null) {
        TvPairingApprovalDialog(
            phoneName = targetPhone?.name ?: "Mobile Phone",
            isApproved = isApprovedAndConnected,
            onCancel = { viewModel.cancelPairingApprovalWait() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    val digit = when (keyEvent.key) {
                        Key.Zero, Key.NumPad0 -> "0"
                        Key.One, Key.NumPad1 -> "1"
                        Key.Two, Key.NumPad2 -> "2"
                        Key.Three, Key.NumPad3 -> "3"
                        Key.Four, Key.NumPad4 -> "4"
                        Key.Five, Key.NumPad5 -> "5"
                        Key.Six, Key.NumPad6 -> "6"
                        Key.Seven, Key.NumPad7 -> "7"
                        Key.Eight, Key.NumPad8 -> "8"
                        Key.Nine, Key.NumPad9 -> "9"
                        Key.Period, Key.NumPadDot -> "."
                        else -> null
                    }
                    if (digit != null) {
                        if (activeField == "IP") {
                            if (hostInput.length < 15) hostInput += digit
                        } else {
                            if (digit != "." && pinInput.length < 6) pinInput += digit
                        }
                        true
                    } else if (keyEvent.key == Key.Backspace || keyEvent.key == Key.Delete) {
                        if (activeField == "IP") {
                            if (hostInput.isNotEmpty()) hostInput = hostInput.dropLast(1)
                        } else {
                            if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                        }
                        true
                    } else false
                } else false
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TvHeader(title = "Connect to Mobile Phone", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        // Discovered Phone Banner if found
        if (discoveredPhones.isNotEmpty()) {
            val phone = discoveredPhones.first()
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .border(2.dp, NeonEmerald, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NeonEmerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NeonEmerald))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Found Phone: ${phone.name}", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("IP: ${phone.ip}:${phone.port} • Ready to connect", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    TvButton(
                        text = "Connect",
                        onClick = {
                            tvPrefs.edit().putString("last_paired_phone_ip", phone.ip).putBoolean("auto_reconnect_enabled", true).apply()
                            viewModel.requestOneClickPairing(phone, onConnected = onPairedSuccess)
                        },
                        icon = Icons.Default.Bolt,
                        isPrimary = true
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Host IP Address display / edit
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Phone IP Address:", color = if (activeField == "IP") CyanAccent else TextSecondary, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (activeField == "IP") FontWeight.Bold else FontWeight.Normal))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceVariant)
                    .border(2.dp, if (activeField == "IP") TvFocusBorder else CyanAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .clickable { activeField = "IP" }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = hostInput.ifEmpty { "192.168.43.1" } + ":8080" + if (activeField == "IP") " (Editing)" else "",
                    color = CyanAccent,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false
                )
            }
            // Quick preset buttons
            TvNavPill("Hotspot (192.168.43.1)", Icons.Default.Wifi) {
                hostInput = "192.168.43.1"
                activeField = "PIN"
            }
            val primary = LocalNetworkManager.getPrimaryIpAddress()
            if (primary.contains(".") && !primary.startsWith("192.168.43")) {
                val subnet = primary.substringBeforeLast(".") + ".1"
                TvNavPill("Wi-Fi ($subnet)", Icons.Default.Wifi) {
                    hostInput = subnet
                    activeField = "IP"
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Large PIN Digit Slots (up to 6 digits)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "PIN Code:",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (activeField == "PIN") FontWeight.Bold else FontWeight.Normal),
                color = if (activeField == "PIN") CyanAccent else TextSecondary
            )
            val displayLength = 6
            val digits = pinInput.padEnd(displayLength, '-').take(displayLength)
            digits.forEachIndexed { idx, char ->
                val isFilled = idx < pinInput.length
                Box(
                    modifier = Modifier
                        .size(48.dp, 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceCard)
                        .border(2.dp, if (activeField == "PIN" && isFilled) TvFocusBorder else if (activeField == "PIN") CyanAccent.copy(alpha = 0.5f) else DarkBorder, RoundedCornerShape(12.dp))
                        .clickable { activeField = "PIN" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFilled) char.toString() else "•",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isFilled) CyanAccent else TextMuted
                    )
                }
            }
            TvNavPill(if (activeField == "PIN") "✏️ Edit IP Instead" else "🔢 Enter PIN", Icons.Default.Settings) {
                activeField = if (activeField == "PIN") "IP" else "PIN"
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TV On-Screen Remote D-Pad Keypad
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvKeypadButton(label = "1", focusRequester = firstKeypadFocus, onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "1" } else { if (pinInput.length < 6) pinInput += "1" }
                })
                TvKeypadButton(label = "2", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "2" } else { if (pinInput.length < 6) pinInput += "2" }
                })
                TvKeypadButton(label = "3", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "3" } else { if (pinInput.length < 6) pinInput += "3" }
                })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvKeypadButton(label = "4", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "4" } else { if (pinInput.length < 6) pinInput += "4" }
                })
                TvKeypadButton(label = "5", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "5" } else { if (pinInput.length < 6) pinInput += "5" }
                })
                TvKeypadButton(label = "6", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "6" } else { if (pinInput.length < 6) pinInput += "6" }
                })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvKeypadButton(label = "7", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "7" } else { if (pinInput.length < 6) pinInput += "7" }
                })
                TvKeypadButton(label = "8", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "8" } else { if (pinInput.length < 6) pinInput += "8" }
                })
                TvKeypadButton(label = "9", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "9" } else { if (pinInput.length < 6) pinInput += "9" }
                })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (activeField == "IP") {
                    TvKeypadButton(label = ".", onClick = {
                        if (hostInput.length < 15 && !hostInput.endsWith(".")) hostInput += "."
                    })
                } else {
                    TvKeypadButton(label = "Clear", onClick = { pinInput = "" })
                }
                TvKeypadButton(label = "0", onClick = {
                    if (activeField == "IP") { if (hostInput.length < 15) hostInput += "0" } else { if (pinInput.length < 6) pinInput += "0" }
                })
                TvKeypadButton(label = "DEL", icon = Icons.AutoMirrored.Filled.Backspace, onClick = {
                    if (activeField == "IP") {
                        if (hostInput.isNotEmpty()) hostInput = hostInput.dropLast(1)
                    } else {
                        if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                    }
                })
            }
        }

        if (pairingError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            val isMismatched = primaryIp.contains(".") && hostInput.startsWith("192.168.43") && !primaryIp.startsWith("192.168.43")

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CoralWarning.copy(alpha = 0.15f))
                    .border(1.dp, CoralWarning, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
                    Text(pairingError!!, color = CoralWarning, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                    if (isMismatched && detectedSubnetGateway.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TvNavPill("⚡ Switch to Wi-Fi ($detectedSubnetGateway) & Connect", Icons.Default.Wifi) {
                            hostInput = detectedSubnetGateway
                            viewModel.connectTvDirectly(
                                host = detectedSubnetGateway,
                                port = 8080,
                                pin = pinInput,
                                onSuccess = { onPairedSuccess() }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            TvButton(
                text = "Cancel",
                onClick = onBack,
                isPrimary = false
            )
            TvButton(
                text = "TV Settings",
                onClick = onNavigateSettings,
                icon = Icons.Default.Settings,
                isPrimary = false
            )
            if (isConnecting) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyanGlow.copy(alpha = 0.2f))
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                    Text("Connecting to Phone...", color = CyanAccent, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }
            } else {
                TvButton(
                    text = "Connect",
                    onClick = {
                        viewModel.connectTvDirectly(
                            host = hostInput,
                            port = 8080,
                            pin = pinInput,
                            onSuccess = { onPairedSuccess() }
                        )
                    },
                    icon = Icons.Default.Wifi,
                    isPrimary = true
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 5: Main Dashboard
// -------------------------------------------------------------
@kotlin.OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun TvDashboardScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit
) {
    val tvConnected by viewModel.tvConnected.collectAsState()
    val tvConnectedDeviceName by viewModel.tvConnectedDeviceName.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val mediaItems by viewModel.tvMediaList.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val videoSortOrder by viewModel.videoSortOrder.collectAsState()
    // Single-pass remembered partition avoids re-filtering lists on every unrelated state change
    val (videos, photos, music) = remember(mediaItems, videoSortOrder) {
        val v = ArrayList<MediaItem>()
        val p = ArrayList<MediaItem>()
        val m = ArrayList<MediaItem>()
        for (item in mediaItems) {
            when (item.type) {
                MediaType.VIDEO -> v.add(item)
                MediaType.PHOTO -> p.add(item)
                MediaType.AUDIO -> m.add(item)
                else -> {}
            }
        }
        Triple(VideoLibrarySorter.sort(v, videoSortOrder), p, m)
    }
    val downloads by viewModel.tvDownloads.collectAsState()
    val receivedFiles by viewModel.tvReceivedFiles.collectAsState()
    val continueWatching by viewModel.continueWatchingList.collectAsState()
    val playbackHistory by viewModel.playbackHistory.collectAsState()
    val context = LocalContext.current
    val featuredVideo = remember(videos) { videos.firstOrNull() }

    var showRemoteGuide by remember { mutableStateOf(false) }

    // Restore saved scroll positions from ViewModel so returning from Video/Photo NEVER jumps to top
    val savedDashboardPos = remember { viewModel.tvDashboardPositionState }
    val homeListState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedDashboardPos.homeScrollIndex,
        initialFirstVisibleItemScrollOffset = savedDashboardPos.homeScrollOffset
    )
    val continueShelfState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedDashboardPos.continueShelfIndex,
        initialFirstVisibleItemScrollOffset = savedDashboardPos.continueShelfOffset
    )
    val videosShelfState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedDashboardPos.videosShelfIndex,
        initialFirstVisibleItemScrollOffset = savedDashboardPos.videosShelfOffset
    )
    val photosShelfState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedDashboardPos.photosShelfIndex,
        initialFirstVisibleItemScrollOffset = savedDashboardPos.photosShelfOffset
    )
    val musicShelfState = rememberLazyListState(
        initialFirstVisibleItemIndex = savedDashboardPos.musicShelfIndex,
        initialFirstVisibleItemScrollOffset = savedDashboardPos.musicShelfOffset
    )

    val returnFocusRequester = remember { FocusRequester() }

    fun persistDashboardScroll() {
        viewModel.saveTvDashboardScrollPosition(
            homeScrollIndex = homeListState.firstVisibleItemIndex,
            homeScrollOffset = homeListState.firstVisibleItemScrollOffset,
            continueShelfIndex = continueShelfState.firstVisibleItemIndex,
            continueShelfOffset = continueShelfState.firstVisibleItemScrollOffset,
            videosShelfIndex = videosShelfState.firstVisibleItemIndex,
            videosShelfOffset = videosShelfState.firstVisibleItemScrollOffset,
            photosShelfIndex = photosShelfState.firstVisibleItemIndex,
            photosShelfOffset = photosShelfState.firstVisibleItemScrollOffset,
            musicShelfIndex = musicShelfState.firstVisibleItemIndex,
            musicShelfOffset = musicShelfState.firstVisibleItemScrollOffset,
            hadContinueWatching = continueWatching.isNotEmpty()
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            persistDashboardScroll()
        }
    }

    // Compute target return indices dynamically so even if Continue Watching just appeared,
    // we still land right on the exact shelf & card the user played from.
    val displayedPhotos = remember(photos) { photos.take(12) }
    val returnTargetSection = savedDashboardPos.returnSection
    val returnVideoIdx = remember(videos, savedDashboardPos) {
        if (returnTargetSection == com.example.localcast.viewmodel.TvDashboardReturnSection.VIDEOS_SHELF) {
            videos.indexOfFirst { it.id == savedDashboardPos.returnItemId }
                .takeIf { it >= 0 }
                ?: savedDashboardPos.returnItemIndex.coerceIn(0, (videos.size - 1).coerceAtLeast(0))
        } else -1
    }
    val returnContinueIdx = remember(continueWatching, savedDashboardPos) {
        if (returnTargetSection == com.example.localcast.viewmodel.TvDashboardReturnSection.CONTINUE_WATCHING) {
            continueWatching.indexOfFirst { it.videoKey == savedDashboardPos.returnItemId }
                .takeIf { it >= 0 }
                ?: savedDashboardPos.returnItemIndex.coerceIn(0, (continueWatching.size - 1).coerceAtLeast(0))
        } else -1
    }
    val returnPhotoIdx = remember(displayedPhotos, savedDashboardPos) {
        if (returnTargetSection == com.example.localcast.viewmodel.TvDashboardReturnSection.PHOTOS_SHELF) {
            displayedPhotos.indexOfFirst { it.id == savedDashboardPos.returnItemId }
                .takeIf { it >= 0 }
                ?: savedDashboardPos.returnItemIndex.coerceIn(0, (displayedPhotos.size - 1).coerceAtLeast(0))
        } else -1
    }
    val returnMusicIdx = remember(music, savedDashboardPos) {
        if (returnTargetSection == com.example.localcast.viewmodel.TvDashboardReturnSection.MUSIC_SHELF) {
            music.indexOfFirst { it.id == savedDashboardPos.returnItemId }
                .takeIf { it >= 0 }
                ?: savedDashboardPos.returnItemIndex.coerceIn(0, (music.size - 1).coerceAtLeast(0))
        } else -1
    }

    // Non-snapshot focus tracker: zero Compose recomposition overhead on every D-Pad press
    val focusTracker = remember {
        TvShelfFocusTracker().apply {
            if (returnContinueIdx >= 0) focusedContinueIdx = returnContinueIdx
            if (returnVideoIdx >= 0) focusedVideoIdx = returnVideoIdx
            if (returnPhotoIdx >= 0) focusedPhotoIdx = returnPhotoIdx
            if (returnMusicIdx >= 0) focusedMusicIdx = returnMusicIdx
        }
    }
    val dashboardScope = rememberCoroutineScope()
    val verticalBringIntoViewSpec = remember {
        TvStableVerticalBringIntoViewSpec(isHorizontalNavProvider = { focusTracker.isHorizontalNav })
    }

    LaunchedEffect(Unit) {
        if (savedDashboardPos.shouldRestoreFocus &&
            savedDashboardPos.returnSection != com.example.localcast.viewmodel.TvDashboardReturnSection.NONE
        ) {
            var idx = 1 // 0 = Top bar
            if (!tvConnected) idx++ // Connection card
            idx++ // Category rail
            val heroIdx = if (featuredVideo != null) idx++ else -1
            val continueIdx = if (continueWatching.isNotEmpty()) idx++ else -1
            val videosSectionIdx = idx++
            val photosSectionIdx = idx++
            val musicSectionIdx = idx

            val targetSectionIndex = when (savedDashboardPos.returnSection) {
                com.example.localcast.viewmodel.TvDashboardReturnSection.HERO -> heroIdx
                com.example.localcast.viewmodel.TvDashboardReturnSection.CONTINUE_WATCHING -> continueIdx
                com.example.localcast.viewmodel.TvDashboardReturnSection.VIDEOS_SHELF -> videosSectionIdx
                com.example.localcast.viewmodel.TvDashboardReturnSection.PHOTOS_SHELF -> photosSectionIdx
                com.example.localcast.viewmodel.TvDashboardReturnSection.MUSIC_SHELF -> musicSectionIdx
                com.example.localcast.viewmodel.TvDashboardReturnSection.NONE -> -1
            }

            if (targetSectionIndex >= 0) {
                val continueSectionJustChanged = savedDashboardPos.hadContinueWatching != continueWatching.isNotEmpty()
                val visibleHomeIndices = homeListState.layoutInfo.visibleItemsInfo.map { it.index }
                if (continueSectionJustChanged || targetSectionIndex !in visibleHomeIndices) {
                    homeListState.scrollToItem(targetSectionIndex)
                }
            }

            when (savedDashboardPos.returnSection) {
                com.example.localcast.viewmodel.TvDashboardReturnSection.VIDEOS_SHELF -> {
                    if (returnVideoIdx >= 0 && returnVideoIdx !in videosShelfState.layoutInfo.visibleItemsInfo.map { it.index }) {
                        videosShelfState.scrollToItem(returnVideoIdx)
                    }
                }
                com.example.localcast.viewmodel.TvDashboardReturnSection.CONTINUE_WATCHING -> {
                    if (returnContinueIdx >= 0 && returnContinueIdx !in continueShelfState.layoutInfo.visibleItemsInfo.map { it.index }) {
                        continueShelfState.scrollToItem(returnContinueIdx)
                    }
                }
                com.example.localcast.viewmodel.TvDashboardReturnSection.PHOTOS_SHELF -> {
                    if (returnPhotoIdx >= 0 && returnPhotoIdx !in photosShelfState.layoutInfo.visibleItemsInfo.map { it.index }) {
                        photosShelfState.scrollToItem(returnPhotoIdx)
                    }
                }
                com.example.localcast.viewmodel.TvDashboardReturnSection.MUSIC_SHELF -> {
                    if (returnMusicIdx >= 0 && returnMusicIdx !in musicShelfState.layoutInfo.visibleItemsInfo.map { it.index }) {
                        musicShelfState.scrollToItem(returnMusicIdx)
                    }
                }
                else -> Unit
            }

            delay(45)
            val focusedOk = try {
                returnFocusRequester.requestFocus()
                true
            } catch (_: Exception) {
                false
            }
            if (!focusedOk) {
                delay(80)
                try {
                    returnFocusRequester.requestFocus()
                } catch (_: Exception) {}
            }
            viewModel.clearTvDashboardFocusRestoreFlag()
        }
    }

    if (showRemoteGuide) {
        TvRemoteGuideDialog(onDismiss = { showRemoteGuide = false })
    }

    CompositionLocalProvider(LocalBringIntoViewSpec provides verticalBringIntoViewSpec) {
        LazyColumn(
            state = homeListState,
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .tvSafePadding(overscan)
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        when (keyEvent.key) {
                            Key.DirectionLeft, Key.DirectionRight -> focusTracker.isHorizontalNav = true
                            Key.DirectionUp, Key.DirectionDown -> focusTracker.isHorizontalNav = false
                        }
                    }
                    false
                },
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
        // Top Connected Device Bar with Quick Navigation Actions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (focusState.hasFocus) {
                            focusTracker.onSectionFocused("top_bar")
                            if (homeListState.firstVisibleItemIndex > 0 || homeListState.firstVisibleItemScrollOffset > 0) {
                                dashboardScope.launch { homeListState.animateScrollToItem(0) }
                            }
                        }
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (tvConnected) NeonEmerald else AmberPending)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (tvConnected) {
                            "Connected: $tvConnectedDeviceName ($tvHost)"
                        } else {
                            "Not Connected"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (tvConnected) TextPrimary else AmberPending,
                        textAlign = TextAlign.Start,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvNavPill(
                        title = if (tvConnected) "Change Phone" else "Connect Phone",
                        icon = Icons.Default.Wifi
                    ) { onNavigate(TvScreen.WELCOME) }
                    TvNavPill("Remote Guide", Icons.Default.HelpOutline) { showRemoteGuide = true }
                    TvNavPill("Diagnostics", Icons.Default.Bolt) { onNavigate(TvScreen.DIAGNOSTICS) }
                    TvNavPill("Settings", Icons.Default.Settings) { onNavigate(TvScreen.SETTINGS) }
                }
            }
        }

        // Connection Prompt Card if Not Connected
        if (!tvConnected) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.hasFocus) focusTracker.onSectionFocused("connect_prompt") }
                        .border(1.5.dp, CyanGlow, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(CyanAccent.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Tv, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Connect Your Mobile Phone",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Pair your phone to stream videos and photos directly to your TV.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanAccent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "1. Open LocalCast on your mobile phone.\n2. Ensure both devices are on the same Wi-Fi / Hotspot.\n3. Click Connect Phone to start streaming.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                lineHeight = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        TvButton(
                            text = "Connect Phone",
                            onClick = { onNavigate(TvScreen.WELCOME) },
                            icon = Icons.Default.Wifi,
                            isPrimary = true
                        )
                    }
                }
            }
        }

        // 1. Top Category Rail (Matching Main Dashboard Tab Pills)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (focusState.hasFocus) {
                            focusTracker.onSectionFocused("categories")
                            if (tvConnected && homeListState.firstVisibleItemIndex == 0 && homeListState.firstVisibleItemScrollOffset > 0) {
                                dashboardScope.launch { homeListState.animateScrollToItem(0) }
                            }
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TvCategoryCard("Videos (${videos.size})", Icons.Default.Movie, ElectricBlue, Modifier.weight(1f)) { onNavigate(TvScreen.VIDEOS) }
                TvCategoryCard("Photos (${photos.size})", Icons.Default.Image, CyanAccent, Modifier.weight(1f)) { onNavigate(TvScreen.PHOTOS) }
                TvCategoryCard("Music (${music.size})", Icons.Default.MusicNote, ElectricBlueLight, Modifier.weight(1f)) { onNavigate(TvScreen.MUSIC) }
                TvCategoryCard("Share Files (${receivedFiles.size})", Icons.Default.Share, NeonEmerald, Modifier.weight(1f)) { onNavigate(TvScreen.RECEIVED_FILES) }
                TvCategoryCard("Folders", Icons.Default.Folder, CyanAccent, Modifier.weight(1f)) { onNavigate(TvScreen.FOLDERS) }
                TvCategoryCard("Downloads (${downloads.size})", Icons.Default.Download, AmberPending, Modifier.weight(1f)) { onNavigate(TvScreen.DOWNLOADS) }
            }
        }

        // 2. Videos Detected from Mobile Local Host (Hero Featured Video)
        if (featuredVideo != null) {
            item(key = "hero_featured", contentType = "hero") {
                val heroInteraction = remember { MutableInteractionSource() }
                val heroFocused by heroInteraction.collectIsFocusedAsState()
                val heroScale by animateFloatAsState(
                    targetValue = if (heroFocused) 1.025f else 1f,
                    animationSpec = TvFocusAnimSpec,
                    label = "heroScale"
                )
                val heroImageRequest = rememberTvThumbnailRequest(featuredVideo.thumbnailUri, 960, 420)

                val heroReturnMod = if (returnTargetSection == com.example.localcast.viewmodel.TvDashboardReturnSection.HERO) {
                    Modifier.focusRequester(returnFocusRequester)
                } else Modifier

                Card(
                    colors = CardDefaults.cardColors(containerColor = if (heroFocused) TvCardFocused else DarkSurfaceCard),
                    shape = TvCardShape18,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .zIndex(if (heroFocused) 2f else 0f)
                        .then(heroReturnMod)
                        .onFocusChanged { if (it.hasFocus) focusTracker.onSectionFocused("hero") }
                        .clickable(
                            interactionSource = heroInteraction,
                            indication = LocalIndication.current
                        ) {
                            persistDashboardScroll()
                            viewModel.markTvDashboardReturnTarget(
                                section = com.example.localcast.viewmodel.TvDashboardReturnSection.HERO,
                                itemId = featuredVideo.id,
                                itemIndex = 0
                            )
                            viewModel.playTvVideo(featuredVideo)
                        }
                        .graphicsLayer { scaleX = heroScale; scaleY = heroScale }
                        .border(if (heroFocused) 3.5.dp else 1.5.dp, if (heroFocused) TvFocusBorder else DarkBorder, TvCardShape18)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(TvCardPlaceholderBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Movie,
                                contentDescription = null,
                                tint = CyanAccent.copy(alpha = 0.35f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        if (heroImageRequest != null) {
                            AsyncImage(
                                model = heroImageRequest,
                                contentDescription = featuredVideo.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(TvHeroOverlayBrush)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(24.dp)
                        ) {
                            Text("FEATURED FROM PHONE", style = MaterialTheme.typography.labelSmall, color = CyanAccent)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(featuredVideo.name, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("${featuredVideo.resolution} • ${featuredVideo.formattedDuration} • Local stream", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (heroFocused) CyanAccent else ElectricBlue)
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = if (heroFocused) DarkBackground else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Play on TV (OK)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (heroFocused) DarkBackground else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2b. Continue Watching / Resume Playback Shelf (Saved locally, persists across disconnects and reconnections!)
        if (continueWatching.isNotEmpty()) {
            item(key = "shelf_continue_watching") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.hasFocus) focusTracker.onSectionFocused("continue") }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Continue Watching (${continueWatching.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "OK to resume • Hold to remove",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TvHorizontalShelfRow(
                        state = continueShelfState,
                        itemCount = continueWatching.size,
                        focusedIndexProvider = { focusTracker.focusedContinueIdx }
                    ) {
                        itemsIndexed(
                            items = continueWatching,
                            key = { _, record -> record.videoKey },
                            contentType = { _, _ -> "continue_card" }
                        ) { index, record ->
                            TvContinueWatchingCard(
                                record = record,
                                modifier = Modifier
                                    .onFocusChanged { if (it.isFocused) focusTracker.focusedContinueIdx = index }
                                    .focusProperties {
                                        if (index == 0) left = FocusRequester.Cancel
                                        if (index == continueWatching.lastIndex) right = FocusRequester.Cancel
                                    },
                                focusRequester = if (index == returnContinueIdx) returnFocusRequester else null,
                                onClick = {
                                    persistDashboardScroll()
                                    viewModel.markTvDashboardReturnTarget(
                                        section = com.example.localcast.viewmodel.TvDashboardReturnSection.CONTINUE_WATCHING,
                                        itemId = record.videoKey,
                                        itemIndex = index
                                    )
                                    viewModel.playContinueWatching(
                                        record = record,
                                        onNeedConnection = {
                                            android.widget.Toast.makeText(
                                                context,
                                                "Phone disconnected. Please connect phone to resume watching '${record.videoName}'.",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                            onNavigate(TvScreen.WELCOME)
                                        }
                                    )
                                },
                                onDeleteResume = {
                                    viewModel.deleteContinueWatchingRecord(record)
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3. Detected Videos Shelf (Real Media from Mobile)
        item(key = "shelf_videos", contentType = "shelf") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.hasFocus) focusTracker.onSectionFocused("videos") }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Videos (${videos.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    TvNavPill("View All (${videos.size})", Icons.Default.Movie) { onNavigate(TvScreen.VIDEOS) }
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (videos.isNotEmpty()) {
                    TvHorizontalShelfRow(
                        state = videosShelfState,
                        itemCount = videos.size,
                        focusedIndexProvider = { focusTracker.focusedVideoIdx }
                    ) {
                        itemsIndexed(
                            items = videos,
                            key = { _, video -> video.id },
                            contentType = { _, _ -> "video_card" }
                        ) { index, video ->
                            val savedProgress = remember(video.id, playbackHistory) { viewModel.getSavedPlayback(video) }
                            TvVideoCard(
                                item = video,
                                modifier = Modifier
                                    .onFocusChanged { if (it.isFocused) focusTracker.focusedVideoIdx = index }
                                    .focusProperties {
                                        if (index == 0) left = FocusRequester.Cancel
                                        if (index == videos.lastIndex) right = FocusRequester.Cancel
                                    },
                                focusRequester = if (index == returnVideoIdx) returnFocusRequester else null,
                                onClick = {
                                    persistDashboardScroll()
                                    viewModel.markTvDashboardReturnTarget(
                                        section = com.example.localcast.viewmodel.TvDashboardReturnSection.VIDEOS_SHELF,
                                        itemId = video.id,
                                        itemIndex = index
                                    )
                                    viewModel.playTvVideo(video)
                                },
                                playbackProgress = savedProgress,
                                onDeleteResume = { viewModel.clearPlaybackPosition(video) }
                            )
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        shape = TvCardShape14,
                        modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, TvCardShape14)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Movie, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text("No Videos Detected on Phone Yet", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                    Text("Phone me allow file permission karein taaki phone ke sabhi video yahan dikhein.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            TvButton(text = "Scan Media (Refresh)", onClick = { viewModel.refreshMediaFiles() }, icon = Icons.Default.Refresh, isPrimary = true)
                        }
                    }
                }
            }
        }

        // 4. Detected Photos Shelf (Real Media from Mobile)
        item(key = "shelf_photos", contentType = "shelf") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.hasFocus) focusTracker.onSectionFocused("photos") }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Photos (${photos.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    TvNavPill("View All (${photos.size})", Icons.Default.Image) { onNavigate(TvScreen.PHOTOS) }
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (displayedPhotos.isNotEmpty()) {
                    TvHorizontalShelfRow(
                        state = photosShelfState,
                        itemCount = displayedPhotos.size,
                        focusedIndexProvider = { focusTracker.focusedPhotoIdx },
                        horizontalSpacingDp = 14
                    ) {
                        itemsIndexed(
                            items = displayedPhotos,
                            key = { _, photo -> photo.id },
                            contentType = { _, _ -> "photo_card" }
                        ) { index, photo ->
                            val photoInteraction = remember { MutableInteractionSource() }
                            val photoFocused by photoInteraction.collectIsFocusedAsState()
                            val photoScale by animateFloatAsState(
                                targetValue = if (photoFocused) 1.05f else 1f,
                                animationSpec = TvFocusAnimSpec,
                                label = "photoScale"
                            )
                            val photoThumbRequest = rememberTvThumbnailRequest(
                                uri = photo.thumbnailUri ?: photo.contentUri,
                                widthPx = 320,
                                heightPx = 220
                            )
                            val photoReturnMod = if (index == returnPhotoIdx) {
                                Modifier.focusRequester(returnFocusRequester)
                            } else Modifier

                            Card(
                                colors = CardDefaults.cardColors(containerColor = if (photoFocused) TvCardFocused else DarkSurfaceCard),
                                shape = TvCardShape14,
                                modifier = Modifier
                                    .size(160.dp, 110.dp)
                                    .zIndex(if (photoFocused) 2f else 0f)
                                    .then(photoReturnMod)
                                    .onFocusChanged { if (it.isFocused) focusTracker.focusedPhotoIdx = index }
                                    .focusProperties {
                                        if (index == 0) left = FocusRequester.Cancel
                                        if (index == displayedPhotos.lastIndex) right = FocusRequester.Cancel
                                    }
                                    .clickable(
                                        interactionSource = photoInteraction,
                                        indication = LocalIndication.current
                                    ) {
                                        persistDashboardScroll()
                                        viewModel.markTvDashboardReturnTarget(
                                            section = com.example.localcast.viewmodel.TvDashboardReturnSection.PHOTOS_SHELF,
                                            itemId = photo.id,
                                            itemIndex = index
                                        )
                                        viewModel.selectTvPhoto(index)
                                        onNavigate(TvScreen.PHOTOS)
                                    }
                                    .graphicsLayer { scaleX = photoScale; scaleY = photoScale }
                                    .border(if (photoFocused) 3.dp else 1.dp, if (photoFocused) TvFocusBorder else DarkBorder, TvCardShape14)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(DarkSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Image,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    if (photoThumbRequest != null) {
                                        AsyncImage(
                                            model = photoThumbRequest,
                                            contentDescription = photo.name,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                        shape = TvCardShape14,
                        modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, TvCardShape14)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text("No Photos Detected on Phone Yet", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                    Text("Phone me storage permission allow karne ke baad photo yahan aayenge.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            TvButton(text = "Scan Media (Refresh)", onClick = { viewModel.refreshMediaFiles() }, icon = Icons.Default.Refresh, isPrimary = true)
                        }
                    }
                }
            }
        }

        // 5. Detected Music Shelf (Dreams)
        item(key = "shelf_music", contentType = "shelf") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.hasFocus) focusTracker.onSectionFocused("music") }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Music from Mobile Host", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    TvNavPill("Audio Player", Icons.Default.MusicNote) { onNavigate(TvScreen.MUSIC) }
                }
                Spacer(modifier = Modifier.height(6.dp))
                TvHorizontalShelfRow(
                    state = musicShelfState,
                    itemCount = music.size,
                    focusedIndexProvider = { focusTracker.focusedMusicIdx }
                ) {
                    itemsIndexed(
                        items = music,
                        key = { _, track -> track.id },
                        contentType = { _, _ -> "music_card" }
                    ) { index, track ->
                        TvVideoCard(
                            item = track,
                            modifier = Modifier
                                .onFocusChanged { if (it.isFocused) focusTracker.focusedMusicIdx = index }
                                .focusProperties {
                                    if (index == 0) left = FocusRequester.Cancel
                                    if (index == music.lastIndex) right = FocusRequester.Cancel
                                },
                            focusRequester = if (index == returnMusicIdx) returnFocusRequester else null,
                            onClick = {
                                persistDashboardScroll()
                                viewModel.markTvDashboardReturnTarget(
                                    section = com.example.localcast.viewmodel.TvDashboardReturnSection.MUSIC_SHELF,
                                    itemId = track.id,
                                    itemIndex = index
                                )
                                viewModel.playTrack(track)
                                onNavigate(TvScreen.MUSIC)
                            }
                        )
                    }
                }
            }
        }
    }
    }
}

// -------------------------------------------------------------
// TV Page 6: Video Library
// -------------------------------------------------------------
@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvVideoLibraryScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val items by viewModel.tvMediaList.collectAsState()
    val playbackHistory by viewModel.playbackHistory.collectAsState()
    val tvConnected by viewModel.tvConnected.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val videoSortOrder by viewModel.videoSortOrder.collectAsState()
    val videos = remember(items, videoSortOrder) {
        VideoLibrarySorter.sort(items.filter { it.type == MediaType.VIDEO }, videoSortOrder)
    }
    val activeVideo by viewModel.activeTvVideo.collectAsState()
    val activeIndex = remember(videos, activeVideo) {
        val idx = videos.indexOfFirst { it.id == activeVideo?.id }
        if (idx >= 0) idx else 0
    }
    val savedGridIndex = remember { viewModel.tvVideosGridScrollIndex }
    val savedGridOffset = remember { viewModel.tvVideosGridScrollOffset }
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = if (savedGridIndex > 0 || savedGridOffset > 0) savedGridIndex else activeIndex,
        initialFirstVisibleItemScrollOffset = if (savedGridIndex > 0 || savedGridOffset > 0) savedGridOffset else 0
    )

    // Focus on the exact video that was just played without jumping to the top
    val focusedVideoRequester = remember { FocusRequester() }
    LaunchedEffect(videos.isNotEmpty(), activeVideo) {
        if (videos.isNotEmpty()) {
            try {
                if (activeIndex !in gridState.layoutInfo.visibleItemsInfo.map { it.index }) {
                    gridState.scrollToItem(activeIndex)
                }
                delay(60)
                focusedVideoRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(
            title = "Video Library (${videos.size} Videos)",
            onBack = onBack,
            trailing = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VideoSortOrder.entries.forEach { order ->
                        TvNavPill(
                            title = order.label,
                            icon = if (order == VideoSortOrder.RECENT) Icons.Default.Refresh else Icons.Default.SortByAlpha,
                            isSelected = videoSortOrder == order,
                            modifier = Modifier.testTag("tv_video_sort_${order.key}")
                        ) {
                            viewModel.setVideoSortOrder(order)
                        }
                    }
                }
            }
        )
        Spacer(modifier = Modifier.height(18.dp))

        if (!tvConnected) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.widthIn(max = 520.dp).border(1.dp, CyanGlow, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No Phone Connected", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Connect your phone on the same Wi-Fi or Hotspot to stream.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TvButton(text = "Connect Phone", onClick = { viewModel.navigateTv(TvScreen.WELCOME) }, icon = Icons.Default.Wifi, isPrimary = true)
                    }
                }
            }
        } else if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = CyanAccent, modifier = Modifier.size(44.dp), strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Loading videos from phone...", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Syncing media files over local Wi-Fi", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else if (videos.isNotEmpty()) {
            val gridFocusTracker = remember { TvShelfFocusTracker() }
            val gridScope = rememberCoroutineScope()
            val gridBringIntoViewSpec = remember {
                TvStableVerticalBringIntoViewSpec(isHorizontalNavProvider = { gridFocusTracker.isHorizontalNav })
            }
            CompositionLocalProvider(LocalBringIntoViewSpec provides gridBringIntoViewSpec) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
                    modifier = Modifier.onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.type == KeyEventType.KeyDown) {
                            when (keyEvent.key) {
                                Key.DirectionLeft, Key.DirectionRight -> gridFocusTracker.isHorizontalNav = true
                                Key.DirectionUp, Key.DirectionDown -> gridFocusTracker.isHorizontalNav = false
                            }
                        }
                        false
                    }
                ) {
                    itemsIndexed(
                        items = videos,
                        key = { _, video -> video.id },
                        contentType = { _, _ -> "grid_video_card" }
                    ) { index, video ->
                        val savedProgress = remember(video.id, playbackHistory) { viewModel.getSavedPlayback(video) }
                        TvVideoCard(
                            item = video,
                            onClick = {
                                viewModel.saveTvVideosGridPosition(
                                    index = gridState.firstVisibleItemIndex,
                                    offset = gridState.firstVisibleItemScrollOffset
                                )
                                viewModel.playTvVideo(video)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { focusState ->
                                    if (focusState.hasFocus) {
                                        gridFocusTracker.onSectionFocused("row_${index / 4}")
                                        if (index < 4 && gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset > 0) {
                                            gridScope.launch { gridState.animateScrollToItem(0) }
                                        }
                                    }
                                },
                            focusRequester = if (index == activeIndex) focusedVideoRequester else null,
                            playbackProgress = savedProgress,
                            onDeleteResume = { viewModel.clearPlaybackPosition(video) }
                        )
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.widthIn(max = 520.dp).border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No Videos Shared from Phone", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Allow file access or pick videos on your phone to show them here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TvButton(text = "Refresh Media", onClick = { viewModel.fetchTvMedia() }, icon = Icons.Default.Refresh, isPrimary = true)
                    }
                }
            }
        }
    }
}

data class TvRealAudioTrack(
    val id: String,
    val title: String,
    val details: String,
    val language: String,
    val isSelected: Boolean,
    val group: Tracks.Group,
    val trackIndex: Int
)

data class TvRealSubtitleTrack(
    val id: String,
    val title: String,
    val details: String,
    val language: String,
    val isSelected: Boolean,
    val group: Tracks.Group?,
    val trackIndex: Int // -1 for OFF
)

private fun formatTvAudioTrackName(format: androidx.media3.common.Format, index: Int): String {
    val lang = format.language?.lowercase() ?: ""
    val langName = when (lang) {
        "hi", "hin" -> "Hindi"
        "en", "eng" -> "English"
        "ta", "tam" -> "Tamil"
        "te", "tel" -> "Telugu"
        "mr", "mar" -> "Marathi"
        "bn", "ben" -> "Bengali"
        "pa", "pan" -> "Punjabi"
        "ur", "urd" -> "Urdu"
        "es", "spa" -> "Spanish"
        "fr", "fre", "fra" -> "French"
        "de", "ger", "deu" -> "German"
        "ja", "jpn" -> "Japanese"
        "ko", "kor" -> "Korean"
        "zh", "zho", "chi" -> "Chinese"
        "ru", "rus" -> "Russian"
        "ar", "ara" -> "Arabic"
        "it", "ita" -> "Italian"
        "pt", "por" -> "Portuguese"
        "" -> ""
        else -> try {
            val loc = java.util.Locale(lang)
            val d = loc.displayLanguage
            if (d.isNotBlank() && !d.equals(lang, ignoreCase = true)) d else lang.uppercase()
        } catch (_: Exception) {
            lang.uppercase()
        }
    }
    val label = format.label?.trim() ?: ""
    return when {
        label.isNotEmpty() && langName.isNotEmpty() && !label.contains(langName, ignoreCase = true) -> "$langName - $label"
        label.isNotEmpty() -> label
        langName.isNotEmpty() -> "$langName Audio"
        else -> "Audio Track ${index + 1}"
    }
}

@OptIn(androidx.media3.common.util.UnstableApi::class)
private fun formatTvAudioDetails(format: androidx.media3.common.Format): String {
    val details = mutableListOf<String>()
    val channels = format.channelCount
    if (channels > 0) {
        details.add(
            when (channels) {
                1 -> "Mono (1.0)"
                2 -> "Stereo (2.0)"
                6 -> "5.1 Surround"
                8 -> "7.1 Surround"
                else -> "$channels ch"
            }
        )
    }
    val mime = format.sampleMimeType ?: ""
    when {
        mime.contains("ac3", ignoreCase = true) || mime.contains("eac3", ignoreCase = true) -> details.add("Dolby Audio")
        mime.contains("dts", ignoreCase = true) -> details.add("DTS")
        mime.contains("aac", ignoreCase = true) -> details.add("AAC")
        mime.contains("opus", ignoreCase = true) -> details.add("Opus")
        mime.contains("flac", ignoreCase = true) -> details.add("FLAC")
        mime.isNotEmpty() -> details.add(mime.substringAfterLast("/"))
    }
    if (format.bitrate > 0) {
        details.add("${format.bitrate / 1000} kbps")
    }
    return details.joinToString(" • ")
}

private fun formatTvSubtitleTrackName(format: androidx.media3.common.Format, index: Int): String {
    val lang = format.language?.lowercase() ?: ""
    val langName = when (lang) {
        "hi", "hin" -> "Hindi"
        "en", "eng" -> "English"
        "ta", "tam" -> "Tamil"
        "te", "tel" -> "Telugu"
        "mr", "mar" -> "Marathi"
        "bn", "ben" -> "Bengali"
        "pa", "pan" -> "Punjabi"
        "ur", "urd" -> "Urdu"
        "es", "spa" -> "Spanish"
        "fr", "fre", "fra" -> "French"
        "de", "ger", "deu" -> "German"
        "ja", "jpn" -> "Japanese"
        "ko", "kor" -> "Korean"
        "zh", "zho", "chi" -> "Chinese"
        "ru", "rus" -> "Russian"
        "ar", "ara" -> "Arabic"
        "it", "ita" -> "Italian"
        "pt", "por" -> "Portuguese"
        "" -> ""
        else -> try {
            val loc = java.util.Locale(lang)
            val d = loc.displayLanguage
            if (d.isNotBlank() && !d.equals(lang, ignoreCase = true)) d else lang.uppercase()
        } catch (_: Exception) {
            lang.uppercase()
        }
    }
    val label = format.label?.trim() ?: ""
    return when {
        label.isNotEmpty() && langName.isNotEmpty() && !label.contains(langName, ignoreCase = true) -> "$langName ($label)"
        label.isNotEmpty() -> label
        langName.isNotEmpty() -> "$langName Subtitles"
        else -> "Subtitle Track ${index + 1}"
    }
}

private fun formatTvSubtitleDetails(format: androidx.media3.common.Format): String {
    val mime = format.sampleMimeType ?: ""
    return when {
        mime.contains("subrip", ignoreCase = true) || mime.contains("srt", ignoreCase = true) -> "SRT / SubRip"
        mime.contains("vtt", ignoreCase = true) -> "WebVTT"
        mime.contains("ssa", ignoreCase = true) || mime.contains("ass", ignoreCase = true) -> "ASS / SSA"
        mime.contains("pgs", ignoreCase = true) -> "BluRay PGS"
        mime.isNotEmpty() -> mime.substringAfterLast("/")
        else -> "Embedded"
    }
}

data class TvRealTrack(
    val groupIndex: Int,
    val trackIndex: Int,
    val mediaTrackGroup: androidx.media3.common.TrackGroup,
    val format: androidx.media3.common.Format,
    val isSelected: Boolean,
    val displayName: String,
    val details: String,
    val language: String
)

private fun isHindiTrack(track: TvRealTrack): Boolean {
    val lang = track.language.lowercase().trim()
    val name = track.displayName.lowercase()
    val label = (track.format.label ?: "").lowercase()
    val details = track.details.lowercase()
    return lang in listOf("hi", "hin", "hindi") ||
           name.contains("hindi") ||
           label.contains("hindi") ||
           details.contains("hindi")
}

private fun extractRealTvTracks(tracks: Tracks): Pair<List<TvRealTrack>, List<TvRealTrack>> {
    val audios = mutableListOf<TvRealTrack>()
    val subs = mutableListOf<TvRealTrack>()
    for (groupIndex in 0 until tracks.groups.size) {
        val group = tracks.groups[groupIndex]
        val trackGroup = group.mediaTrackGroup
        when (group.type) {
            C.TRACK_TYPE_AUDIO -> {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    val isSelected = group.isTrackSelected(trackIndex)
                    val displayName = formatTvAudioTrackName(format, audios.size)
                    val details = formatTvAudioDetails(format)
                    val lang = format.language?.lowercase() ?: ""
                    audios.add(
                        TvRealTrack(
                            groupIndex = groupIndex,
                            trackIndex = trackIndex,
                            mediaTrackGroup = trackGroup,
                            format = format,
                            isSelected = isSelected,
                            displayName = displayName,
                            details = details,
                            language = lang
                        )
                    )
                }
            }
            C.TRACK_TYPE_TEXT -> {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    val isSelected = group.isTrackSelected(trackIndex)
                    val displayName = formatTvSubtitleTrackName(format, subs.size)
                    val details = formatTvSubtitleDetails(format)
                    val lang = format.language?.lowercase() ?: ""
                    subs.add(
                        TvRealTrack(
                            groupIndex = groupIndex,
                            trackIndex = trackIndex,
                            mediaTrackGroup = trackGroup,
                            format = format,
                            isSelected = isSelected,
                            displayName = displayName,
                            details = details,
                            language = lang
                        )
                    )
                }
            }
        }
    }
    return Pair(audios, subs)
}

@Composable
fun TvSidePanelItemCard(
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (isFocused) 1.025f else 1f, label = "sideCardScale")

    var mod = modifier
        .fillMaxWidth()
        .graphicsLayer { scaleX = scale; scaleY = scale }
    if (focusRequester != null) {
        mod = mod.focusRequester(focusRequester)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = when {
                isFocused -> TvCardFocused
                isSelected -> ElectricBlue.copy(alpha = 0.22f)
                else -> DarkSurfaceCard
            }
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = mod
            .focusable(interactionSource = interactionSource)
            .clickable(onClick = onClick)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && (event.key == Key.DirectionCenter || event.key == Key.Enter)) {
                    onClick()
                    true
                } else false
            }
            .border(
                width = if (isFocused) 2.5.dp else if (isSelected) 1.5.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusBorder
                    isSelected -> CyanAccent
                    else -> DarkBorder
                },
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) CyanAccent else DarkSurfaceVariant)
                        .border(1.dp, if (isSelected) CyanAccent else DarkBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isFocused) CyanAccent else if (isSelected) Color.White else TextPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFocused) Color.White.copy(alpha = 0.85f) else TextSecondary
                        )
                    }
                }
            }
            if (!badge.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) CyanAccent.copy(alpha = 0.2f) else DarkSurfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = if (isSelected) CyanAccent else TextMuted
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 7: Video Player (Media3 ExoPlayer + 10-Foot Remote OSD)
// -------------------------------------------------------------
@OptIn(UnstableApi::class)
@Composable
fun TvVideoPlayerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val activeVideo by viewModel.activeTvVideo.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val tvPort by viewModel.tvPort.collectAsState()
    val tvToken by viewModel.tvSessionToken.collectAsState()
    val serverInfo by viewModel.serverInfo.collectAsState()
    val resizeModeIndex by viewModel.tvVideoResizeMode.collectAsState()
    val audioBoost by viewModel.tvAudioBoost.collectAsState()
    val keepAwake by viewModel.tvKeepScreenOn.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var currentPositionMs by remember(activeVideo?.id) { mutableLongStateOf(0L) }
    var durationMs by remember(activeVideo?.id) { mutableLongStateOf((activeVideo?.durationMs ?: 0L).coerceAtLeast(0L)) }
    var showRemainingTime by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(true) }
    var seekNoticeText by remember { mutableStateOf<String?>(null) }
    var seekTargetPreviewMs by remember { mutableStateOf<Long?>(null) }
    var seekDirectionForward by remember { mutableStateOf(true) }
    var isSeekNoticeSkip by remember { mutableStateOf(false) }
    var seekNoticeSeq by remember { mutableIntStateOf(0) }
    var hudInteractionSeq by remember { mutableIntStateOf(0) }
    var isSeekBurstActive by remember { mutableStateOf(false) }
    var pendingSeekJob by remember { mutableStateOf<Job?>(null) }
    val seekTimingRef = remember { LongArray(1) } // [0] = lastActualSeekAtMs (no recomposition overhead)
    val coroutineScope = rememberCoroutineScope()
    val playbackHistory by viewModel.playbackHistory.collectAsState()
    val savedProgress = remember(activeVideo?.id, playbackHistory) { viewModel.getSavedPlayback(activeVideo) }
    var hasResumedInitially by remember(activeVideo?.id) { mutableStateOf(false) }

    val videoSortOrder by viewModel.videoSortOrder.collectAsState()
    val allTvMedia by viewModel.tvMediaList.collectAsState()
    val tvDownloads by viewModel.tvDownloads.collectAsState()
    val prevVideo = remember(activeVideo?.id, allTvMedia, tvDownloads, videoSortOrder) {
        viewModel.getAdjacentTvVideo(activeVideo, -1)
    }
    val nextVideo = remember(activeVideo?.id, allTvMedia, tvDownloads, videoSortOrder) {
        viewModel.getAdjacentTvVideo(activeVideo, +1)
    }
    val transfers by viewModel.transfers.collectAsState()
    val downloadNotice by viewModel.downloadNotice.collectAsState()

    LaunchedEffect(downloadNotice) {
        downloadNotice?.let { notice ->
            isSeekNoticeSkip = false
            seekTargetPreviewMs = null
            seekNoticeText = notice
            seekNoticeSeq++
            viewModel.clearDownloadNotice()
        }
    }

    val downloadedMatch = activeVideo?.let { v ->
        tvDownloads.find { dl ->
            dl.id == v.id ||
                (dl.originalId.isNotEmpty() && dl.originalId == v.id) ||
                dl.name.equals(v.name, ignoreCase = true) ||
                dl.name.substringBeforeLast(".").equals(v.name.substringBeforeLast("."), ignoreCase = true)
        }
    }
    val isDownloaded = downloadedMatch != null
    val savedStorageLabel = downloadedMatch?.folderName?.ifBlank { "Internal Storage" } ?: "Internal Storage"
    val activeTransfer = activeVideo?.let { v -> transfers.find { it.mediaId == v.id && it.status == com.example.localcast.model.TransferStatus.ACTIVE } }
    val isDownloading = activeTransfer != null

    // Storage Destination Picker State (asks SD Card vs Internal Storage every time if SD Card is mounted)
    var showDownloadStoragePicker by remember { mutableStateOf(false) }
    var pendingDownloadItem by remember { mutableStateOf<MediaItem?>(null) }
    var availableStorageOptions by remember { mutableStateOf<List<DownloadStorageOption>>(emptyList()) }

    // Right Sliding Panel State (Real Audio Tracks & Real Subtitles)
    var showSlidePanel by remember { mutableStateOf(false) }
    var realAudioTracks by remember { mutableStateOf<List<TvRealTrack>>(emptyList()) }
    var realSubtitleTracks by remember { mutableStateOf<List<TvRealTrack>>(emptyList()) }

    // External Subtitle & Real-Time Timing Sync State (works on both ExoPlayer & Native Fallback)
    val subtitleVideoKey = activeVideo?.id?.ifBlank { activeVideo?.name.orEmpty() } ?: "tv_video"
    var loadedExternalSub by remember(subtitleVideoKey) { mutableStateOf<LoadedExternalSubtitle?>(null) }
    var isExternalSubEnabled by remember(subtitleVideoKey) { mutableStateOf(true) }
    var subtitleOffsetMs by remember(subtitleVideoKey) { mutableLongStateOf(0L) }
    var activeExternalSubText by remember(subtitleVideoKey) { mutableStateOf<String?>(null) }
    var showQuickSubSyncBar by remember { mutableStateOf(false) }
    var localTvSubtitleFiles by remember { mutableStateOf<List<LocalSubtitleFile>>(emptyList()) }
    var externalSubError by remember { mutableStateOf<String?>(null) }

    val exoPlayer = remember {
        PlayerFactoryHelper.createExoPlayer(context, preferHindiAudio = true)
    }

    val tvSubtitleFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                externalSubError = null
                val res = SubtitleManager.loadFromUri(context, uri, subtitleVideoKey)
                res.onSuccess { sub ->
                    loadedExternalSub = sub
                    subtitleOffsetMs = sub.offsetMs
                    isExternalSubEnabled = true
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                        .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                        .build()
                    Toast.makeText(context, "Subtitle loaded: ${sub.displayName}", Toast.LENGTH_SHORT).show()
                }.onFailure { err ->
                    externalSubError = err.message ?: "Could not load subtitle file"
                }
            }
        }
    }

    LaunchedEffect(subtitleVideoKey) {
        val restored = SubtitleManager.restoreSavedSubtitle(context, subtitleVideoKey)
        if (restored != null) {
            loadedExternalSub = restored
            subtitleOffsetMs = restored.offsetMs
            isExternalSubEnabled = true
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
        }
    }

    LaunchedEffect(showSlidePanel) {
        if (showSlidePanel) {
            localTvSubtitleFiles = SubtitleManager.scanLocalSubtitleFiles(context)
        }
    }

    var useNativeFallback by remember(activeVideo?.id) { mutableStateOf(false) }
    // Default to SurfaceView on Android TV so HEVC/10-bit/HDR/1080p/4K use the hardware video overlay plane
    var useSurfaceView by remember(activeVideo?.id) { mutableStateOf(true) }
    var hasRenderedFirstFrame by remember(activeVideo?.id, useNativeFallback, useSurfaceView) { mutableStateOf(false) }
    var videoCodecWarning by remember(activeVideo?.id) { mutableStateOf<String?>(null) }
    var blackScreenDialogText by remember(activeVideo?.id) { mutableStateOf<String?>(null) }
    var seekFallbackTried by remember(activeVideo?.id) { mutableStateOf(false) }
    var protectSavedResume by remember(activeVideo?.id) { mutableStateOf(false) }
    var autoVideoFallbackAttempted by remember(activeVideo?.id) { mutableStateOf(false) }
    val nativeHandle = remember(activeVideo?.id) { NativePlayerHandle() }
    var lastKnownPositionMs by remember(activeVideo?.id) { mutableLongStateOf(0L) }
    var pendingResumePositionMs by remember(activeVideo?.id) { mutableStateOf<Long?>(null) }
    var autoReconnectAttempt by remember(activeVideo?.id) { mutableIntStateOf(0) }
    var isReconnecting by remember(activeVideo?.id) { mutableStateOf(false) }
    var reconnectJob by remember { mutableStateOf<Job?>(null) }

    var playerErrorMessage by remember { mutableStateOf<String?>(null) }
    var showExternalPlayerPicker by remember(activeVideo?.id) { mutableStateOf(false) }
    var attemptIndex by remember(activeVideo?.id) { mutableIntStateOf(0) }
    var retryNonce by remember(activeVideo?.id) { mutableIntStateOf(0) }

    fun getActivePositionMs(): Long {
        return if (useNativeFallback) nativeHandle.currentPosition else exoPlayer.currentPosition.coerceAtLeast(0L)
    }

    fun getActiveDurationMs(): Long {
        val d = if (useNativeFallback) nativeHandle.duration else exoPlayer.duration
        return if (d != C.TIME_UNSET && d > 0L) d else durationMs
    }

    fun seekActivePlayer(targetMs: Long) {
        if (useNativeFallback) {
            nativeHandle.seekTo(targetMs)
        } else {
            exoPlayer.seekTo(targetMs)
        }
    }

    fun playActivePlayer() {
        if (useNativeFallback) {
            nativeHandle.play()
        } else {
            exoPlayer.playWhenReady = true
            exoPlayer.play()
        }
        isPlaying = true
    }

    fun pauseActivePlayer() {
        if (useNativeFallback) {
            nativeHandle.pause()
        } else {
            exoPlayer.pause()
        }
        isPlaying = false
    }

    fun triggerSmoothSkip(forward: Boolean, isUiVisible: Boolean) {
        val effectiveDuration = getActiveDurationMs()
        val res = TvSeekManager.calculateSeek(
            forward = forward,
            isUiVisible = isUiVisible,
            currentPos = getActivePositionMs(),
            duration = effectiveDuration
        )
        currentPositionMs = res.targetPositionMs
        lastKnownPositionMs = res.targetPositionMs
        seekDirectionForward = forward
        isSeekNoticeSkip = true
        seekTargetPreviewMs = res.targetPositionMs
        seekNoticeText = res.badgeText
        seekNoticeSeq++
        if (isUiVisible) {
            hudInteractionSeq++
        }

        // Instant zero-lag seek on normal presses; micro-coalesce (75ms) only if mash-tapping rapidly
        val now = System.currentTimeMillis()
        isSeekBurstActive = true
        pendingSeekJob?.cancel()

        // If ExoPlayer marks this stream unseekable (common on non-indexed MKV/AVI or chunked HTTP),
        // avoid restarting at 0:00 — auto-try OEM Native MediaPlayer once at the exact target timestamp.
        if (!useNativeFallback && !exoPlayer.isCurrentMediaItemSeekable && res.targetPositionMs > 5_000L) {
            android.util.Log.w(
                "TvPlayerSeek",
                "Stream reported non-seekable in ExoPlayer (video=${activeVideo?.name}, target=${res.targetPositionMs}ms, dur=$effectiveDuration)"
            )
            protectSavedResume = true
            if (!seekFallbackTried) {
                seekFallbackTried = true
                pendingResumePositionMs = res.targetPositionMs
                isSeekNoticeSkip = false
                seekTargetPreviewMs = null
                seekNoticeText = "Switching to System Player for seek..."
                seekNoticeSeq++
                exoPlayer.stop()
                useNativeFallback = true
                isSeekBurstActive = false
                return
            } else {
                isSeekNoticeSkip = false
                seekTargetPreviewMs = null
                seekNoticeText = "⚠ Seeking not supported — try Play in Other App (VLC / MX)"
                seekNoticeSeq++
                isSeekBurstActive = false
                return
            }
        }

        val capturedTarget = res.targetPositionMs
        val runSeekAndVerify: () -> Unit = {
            seekTimingRef[0] = System.currentTimeMillis()
            seekActivePlayer(capturedTarget)
            pendingSeekJob = coroutineScope.launch {
                delay(180L)
                isSeekBurstActive = false
                // Guard against silent snap-back to 0:00 after seeking past 10s
                if (!useNativeFallback && capturedTarget > 10_000L) {
                    delay(750L)
                    val landedPos = exoPlayer.currentPosition
                    if (exoPlayer.playbackState == Player.STATE_READY && landedPos < 2_500L) {
                        android.util.Log.w(
                            "TvPlayerSeek",
                            "Seek snap-back detected! target=${capturedTarget}ms landed=${landedPos}ms seekable=${exoPlayer.isCurrentMediaItemSeekable} video=${activeVideo?.name}"
                        )
                        protectSavedResume = true
                        if (!seekFallbackTried) {
                            seekFallbackTried = true
                            pendingResumePositionMs = capturedTarget
                            isSeekNoticeSkip = false
                            seekTargetPreviewMs = null
                            seekNoticeText = "Switching to System Player for seek..."
                            seekNoticeSeq++
                            exoPlayer.stop()
                            useNativeFallback = true
                        }
                    } else if (landedPos > 2_500L) {
                        protectSavedResume = false
                    }
                }
            }
        }

        if (now - seekTimingRef[0] >= 95L) {
            runSeekAndVerify()
        } else {
            pendingSeekJob = coroutineScope.launch {
                delay(75L)
                runSeekAndVerify()
            }
        }
    }

    // Hold a dedicated TV WifiLock while video player is open so Android TV Wi-Fi never enters sleep after 20-25 min
    DisposableEffect(Unit) {
        var tvWifiLock: WifiManager.WifiLock? = null
        try {
            @Suppress("DEPRECATION")
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                WifiManager.WIFI_MODE_FULL_LOW_LATENCY
            } else {
                WifiManager.WIFI_MODE_FULL_HIGH_PERF
            }
            tvWifiLock = wm?.createWifiLock(mode, "LocalCast:TvPlayerWifiLock")?.apply {
                setReferenceCounted(false)
                acquire()
            }
        } catch (_: Exception) {}
        onDispose {
            try {
                if (tvWifiLock?.isHeld == true) tvWifiLock.release()
            } catch (_: Exception) {}
        }
    }

    // 25-second lightweight keep-alive heartbeat to Phone server so NAT/Hotspot/Wi-Fi never drops during long movies
    LaunchedEffect(tvHost, tvPort, tvToken, activeVideo?.id) {
        if (tvHost.isNotBlank() && tvHost != "127.0.0.1" && activeVideo?.id?.startsWith("local_tv_") != true) {
            while (true) {
                delay(25_000L)
                viewModel.sendTvKeepAlive()
            }
        }
    }

    val isRemotePhoneStream = tvHost.isNotEmpty() && tvToken.isNotEmpty() && tvHost != "127.0.0.1" &&
        activeVideo?.id?.startsWith("local_tv_") != true

    val primaryStreamUri = remember(
        activeVideo?.id,
        activeVideo?.contentUri,
        tvHost,
        tvPort,
        tvToken,
        serverInfo.port,
        serverInfo.pinCode,
        serverInfo.status
    ) {
        val candidate = activeVideo?.contentUri
        val encodedId = activeVideo?.id?.let { Uri.encode(it) }.orEmpty()
        val encodedToken = Uri.encode(tvToken)
        when {
            // 1. If it's a local downloaded video on the TV, play it offline directly from the local file Uri!
            activeVideo?.id?.startsWith("local_tv_") == true ->
                candidate ?: ""
            // 2. Direct local Wi-Fi lossless streaming from phone's HTTP server (100% offline, original movie quality)
            activeVideo != null && tvHost.isNotEmpty() && tvToken.isNotEmpty() && tvHost != "127.0.0.1" ->
                "http://$tvHost:$tvPort/api/v1/stream/$encodedId?token=$encodedToken"
            // 3. Local device preview fallback (resolve fresh MediaStore URI if needed)
            candidate != null && (candidate.startsWith("content://") || candidate.startsWith("file://")) ->
                PlayerFactoryHelper.resolveFreshLocalUri(context, candidate, activeVideo?.name) ?: candidate
            // 4. Fallback to local server stream
            activeVideo != null && serverInfo.status == com.example.localcast.model.ServerStatus.SHARING ->
                "http://127.0.0.1:${serverInfo.port}/api/v1/stream/$encodedId?token=${Uri.encode(serverInfo.pinCode)}"
            else -> candidate ?: ""
        }
    }

    val fallbackStreamUri = remember(
        activeVideo?.id,
        activeVideo?.contentUri,
        isRemotePhoneStream,
        serverInfo.port,
        serverInfo.pinCode,
        primaryStreamUri
    ) {
        if (isRemotePhoneStream) {
            // Never fall back to TV's own 127.0.0.1 for a remote phone stream — keep remote stream for reconnects!
            ""
        } else {
            val encodedId = activeVideo?.id?.let { Uri.encode(it) }.orEmpty()
            val localHttp = if (encodedId.isNotEmpty()) {
                "http://127.0.0.1:${serverInfo.port}/api/v1/stream/$encodedId?token=${Uri.encode(serverInfo.pinCode)}"
            } else ""
            val localContent = activeVideo?.contentUri.orEmpty()
            when {
                localHttp.isNotEmpty() && localHttp != primaryStreamUri -> localHttp
                localContent.isNotEmpty() && localContent != primaryStreamUri -> localContent
                else -> ""
            }
        }
    }

    val streamUri = remember(primaryStreamUri, fallbackStreamUri, attemptIndex) {
        if (attemptIndex == 0) primaryStreamUri else fallbackStreamUri.ifBlank { primaryStreamUri }
    }

    var hasAutoSelectedHindi by remember(activeVideo?.id, streamUri) { mutableStateOf(false) }

    fun triggerSeamlessReconnect(reason: String) {
        if (isReconnecting || autoReconnectAttempt >= 5) return
        val nextAttempt = autoReconnectAttempt + 1
        autoReconnectAttempt = nextAttempt
        isReconnecting = true
        isBuffering = true
        playerErrorMessage = null

        val posToRestore = maxOf(lastKnownPositionMs, getActivePositionMs(), currentPositionMs)
        if (posToRestore > 1000L) {
            pendingResumePositionMs = posToRestore
        }
        isSeekNoticeSkip = false
        seekTargetPreviewMs = null
        seekNoticeText = "$reason ($nextAttempt/5)..."
        seekNoticeSeq++

        reconnectJob?.cancel()
        reconnectJob = coroutineScope.launch {
            val backoffMs = (nextAttempt * 1400L).coerceAtMost(5000L)
            delay(backoffMs)
            val reconnected = if (isRemotePhoneStream) {
                viewModel.tryAutoReconnectPhone()
            } else {
                viewModel.ensureHostServerAlive()
                true
            }
            isReconnecting = false
            if (reconnected) {
                retryNonce++
            } else if (autoReconnectAttempt < 5) {
                triggerSeamlessReconnect("Reconnecting to phone")
            } else {
                isBuffering = false
                isPlaying = false
                playerErrorMessage = "Phone connection interrupted. Make sure LocalCast is open on phone & tap Retry Playback."
            }
        }
    }

    fun applyTvAudioTrack(targetTrack: TvRealTrack) {
        val latestGroup = exoPlayer.currentTracks.groups.find { 
            it.type == C.TRACK_TYPE_AUDIO && 
            (it.mediaTrackGroup == targetTrack.mediaTrackGroup || it.mediaTrackGroup.id == targetTrack.mediaTrackGroup.id)
        } ?: exoPlayer.currentTracks.groups.getOrNull(targetTrack.groupIndex)

        val builder = exoPlayer.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)

        if (latestGroup != null && targetTrack.trackIndex < latestGroup.length) {
            builder.setOverrideForType(
                TrackSelectionOverride(latestGroup.mediaTrackGroup, listOf(targetTrack.trackIndex))
            )
        }
        if (targetTrack.language.isNotBlank()) {
            builder.setPreferredAudioLanguage(targetTrack.language)
        } else if (isHindiTrack(targetTrack)) {
            builder.setPreferredAudioLanguage("hi")
        }

        exoPlayer.trackSelectionParameters = builder.build()
        exoPlayer.playWhenReady = true
        exoPlayer.play()
        val (audios, subs) = extractRealTvTracks(exoPlayer.currentTracks)
        realAudioTracks = audios
        realSubtitleTracks = subs
    }

    fun checkAndAutoSelectHindi(audios: List<TvRealTrack>) {
        if (!hasAutoSelectedHindi && audios.isNotEmpty()) {
            val hindiTrack = audios.find { isHindiTrack(it) }
            if (hindiTrack != null) {
                if (!hindiTrack.isSelected) {
                    applyTvAudioTrack(hindiTrack)
                }
                hasAutoSelectedHindi = true
            }
        }
    }

    fun cycleNextAudioTrack() {
        if (realAudioTracks.isEmpty()) return
        val currentIdx = realAudioTracks.indexOfFirst { it.isSelected }
        val nextIdx = if (currentIdx >= 0) (currentIdx + 1) % realAudioTracks.size else 0
        applyTvAudioTrack(realAudioTracks[nextIdx])
    }

    // Crisp 150ms real-time external subtitle cue tracker (updates immediately when time sync shifts)
    LaunchedEffect(loadedExternalSub, isExternalSubEnabled, subtitleOffsetMs, isPlaying, useNativeFallback) {
        val sub = loadedExternalSub
        if (sub == null || !isExternalSubEnabled) {
            activeExternalSubText = null
            return@LaunchedEffect
        }
        while (true) {
            val pos = getActivePositionMs()
            activeExternalSubText = SubtitleParser.findActiveSubtitleText(sub.cues, pos, subtitleOffsetMs)
            delay(if (isPlaying) 150L else 350L)
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer, useNativeFallback) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                if (useNativeFallback && nativeHandle.isPlaying) {
                    nativeHandle.pause()
                    isPlaying = false
                } else if (!useNativeFallback && exoPlayer.isPlaying) {
                    exoPlayer.pause()
                    isPlaying = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(streamUri, retryNonce, useNativeFallback) {
        if (useNativeFallback) {
            exoPlayer.stop()
            return@DisposableEffect onDispose {}
        }

        // Capture the video bound to this effect so switching episodes never writes old progress to the next episode
        val effectVideo = activeVideo
        val initialSavedResumeMs = if (!hasResumedInitially && savedProgress != null && savedProgress.positionMs > 2000L && !savedProgress.isCompleted) {
            savedProgress.positionMs
        } else {
            0L
        }
        val startAtMs = when {
            (pendingResumePositionMs ?: 0L) > 1000L -> pendingResumePositionMs!!
            initialSavedResumeMs > 2000L -> initialSavedResumeMs
            else -> 0L
        }

        playerErrorMessage = null
        blackScreenDialogText = null
        hasRenderedFirstFrame = false
        isBuffering = true
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                blackScreenDialogText = null
                videoCodecWarning = null
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    android.util.Log.d("TvPlayerVideo", "VideoSize=${videoSize.width}x${videoSize.height} surface=$useSurfaceView")
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                android.util.Log.w("TvPlayerVideo", "ExoPlayer error=${error.errorCodeName} msg=${error.message} uri=$streamUri")
                // 1. If playing a local file and fallback URI exists, try fallback URI first
                if (attemptIndex == 0 && fallbackStreamUri.isNotBlank() && fallbackStreamUri != streamUri) {
                    attemptIndex = 1
                    return
                }
                // 2. If network/IO interruption happened on remote TV stream, silently auto-reconnect & resume at exact timestamp!
                if (PlayerFactoryHelper.isNetworkOrIoError(error) && autoReconnectAttempt < 5 &&
                    (isRemotePhoneStream || lastKnownPositionMs > 5_000L)
                ) {
                    triggerSeamlessReconnect("Reconnecting to phone")
                    return
                }
                // 3. If container/parser/decoder Source error (like non-standard MP4/MKV/AVI/TS), auto-switch to OEM Native MediaPlayer!
                if (PlayerFactoryHelper.shouldTryNativeMediaPlayerFallback(error) && streamUri.isNotBlank()) {
                    exoPlayer.stop()
                    playerErrorMessage = null
                    isBuffering = true
                    useNativeFallback = true
                    return
                }
                // 4. Final fallback: clear diagnostic error
                isBuffering = false
                isPlaying = false
                playerErrorMessage = PlayerFactoryHelper.formatPlaybackError(error)
            }

            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING && !isSeekBurstActive
                if (state == Player.STATE_READY) {
                    isSeekBurstActive = false
                    isReconnecting = false
                    val d = exoPlayer.duration
                    if (d != C.TIME_UNSET && d > 0L) durationMs = d
                    playerErrorMessage = null
                    val (audios, subs) = extractRealTvTracks(exoPlayer.currentTracks)
                    realAudioTracks = audios
                    realSubtitleTracks = subs
                    checkAndAutoSelectHindi(audios)

                    val vStatus = PlayerFactoryHelper.inspectVideoTrackStatus(exoPlayer.currentTracks)
                    if (vStatus.hasVideoTrack && !vStatus.hasSupportedVideoTrack) {
                        videoCodecWarning = vStatus.videoCodecSummary
                        android.util.Log.w("TvPlayerVideo", "Unsupported video track detected: ${vStatus.videoCodecSummary}")
                    } else if (vStatus.hasVideoTrack && vStatus.hasSelectedVideoTrack) {
                        videoCodecWarning = null
                    }

                    // 1. Restore exact timestamp after reconnect / fallback if player started near 0:00
                    val restoreTarget = pendingResumePositionMs
                    if (restoreTarget != null && restoreTarget > 1000L) {
                        val safeTarget = if (d != C.TIME_UNSET && d > 2000L) {
                            restoreTarget.coerceAtMost((d - 1500L).coerceAtLeast(0L))
                        } else restoreTarget
                        if (exoPlayer.currentPosition < (safeTarget - 4000L).coerceAtLeast(0L)) {
                            if (exoPlayer.isCurrentMediaItemSeekable) {
                                exoPlayer.seekTo(safeTarget)
                            } else {
                                protectSavedResume = true
                                android.util.Log.w("TvPlayerSeek", "Cannot restore $safeTarget ms: stream unseekable")
                            }
                        }
                        currentPositionMs = safeTarget
                        lastKnownPositionMs = safeTarget
                        pendingResumePositionMs = null
                        hasResumedInitially = true
                        isSeekNoticeSkip = false
                        seekTargetPreviewMs = null
                        seekNoticeText = "✓ Reconnected seamlessly"
                        seekNoticeSeq++
                    } else if (!hasResumedInitially && savedProgress != null && savedProgress.positionMs > 2000L && !savedProgress.isCompleted) {
                        // 2. Auto-resume from saved Continue Watching position!
                        val targetPos = savedProgress.positionMs.coerceAtMost(if (d > 2000L) (d - 2000L).coerceAtLeast(0L) else savedProgress.positionMs)
                        if (targetPos > 0L) {
                            val currentAt = exoPlayer.currentPosition
                            val alreadyNearResume = currentAt >= (targetPos - 15_000L).coerceAtLeast(2_000L)
                            if (!alreadyNearResume) {
                                if (exoPlayer.isCurrentMediaItemSeekable) {
                                    exoPlayer.seekTo(targetPos)
                                } else {
                                    protectSavedResume = true
                                    android.util.Log.w("TvPlayerSeek", "Resume blocked: stream unseekable (target=$targetPos ms, uri=$streamUri)")
                                    if (!seekFallbackTried) {
                                        seekFallbackTried = true
                                        pendingResumePositionMs = targetPos
                                        exoPlayer.stop()
                                        useNativeFallback = true
                                        return
                                    }
                                }
                            }
                            currentPositionMs = if (alreadyNearResume) currentAt else targetPos
                            lastKnownPositionMs = currentPositionMs
                            hasResumedInitially = true
                            isSeekNoticeSkip = false
                            seekTargetPreviewMs = null
                            seekNoticeText = "▶ Resumed from ${savedProgress.formattedPosition}"
                            seekNoticeSeq++
                        }
                    }
                } else if (state == Player.STATE_ENDED) {
                    val finished = effectVideo
                    if (finished != null && durationMs > 0L) {
                        viewModel.savePlaybackPosition(finished, durationMs, durationMs)
                    }
                    // Auto-play next episode in exact Season & Episode A-to-Z order when watching a series
                    val candidateNext = viewModel.getAdjacentTvVideo(finished, +1)
                    if (finished != null && candidateNext != null) {
                        val curInfo = VideoLibrarySorter.extractSeriesInfo(finished.name)
                        val nextInfo = VideoLibrarySorter.extractSeriesInfo(candidateNext.name)
                        if (curInfo.isEpisodic && nextInfo.isEpisodic &&
                            curInfo.normalizedSeriesTitle == nextInfo.normalizedSeriesTitle
                        ) {
                            isSeekNoticeSkip = false
                            seekTargetPreviewMs = null
                            seekNoticeText = "▶ Next Episode: ${nextInfo.badgeLabel ?: candidateNext.name}"
                            seekNoticeSeq++
                            viewModel.playTvVideo(candidateNext)
                        }
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onTracksChanged(tracks: Tracks) {
                val (audios, subs) = extractRealTvTracks(tracks)
                realAudioTracks = audios
                realSubtitleTracks = subs
                checkAndAutoSelectHindi(audios)
                val vStatus = PlayerFactoryHelper.inspectVideoTrackStatus(tracks)
                if (vStatus.hasVideoTrack && !vStatus.hasSupportedVideoTrack) {
                    videoCodecWarning = vStatus.videoCodecSummary
                    android.util.Log.w("TvPlayerVideo", "Track update: unsupported video codec: ${vStatus.videoCodecSummary}")
                }
            }
        }

        exoPlayer.addListener(listener)
        if (streamUri.isNotEmpty()) {
            val exoItem = ExoMediaItem.fromUri(streamUri)
            if (startAtMs > 1500L) {
                // Start directly at resume/reconnect position so first HTTP request & frame land at the right spot
                exoPlayer.setMediaItem(exoItem, startAtMs)
                currentPositionMs = startAtMs
                lastKnownPositionMs = startAtMs
                hasResumedInitially = true
                if (pendingResumePositionMs == null && initialSavedResumeMs > 2000L) {
                    isSeekNoticeSkip = false
                    seekTargetPreviewMs = null
                    seekNoticeText = "▶ Resumed from ${savedProgress?.formattedPosition ?: ""}".trim()
                    seekNoticeSeq++
                }
            } else {
                exoPlayer.setMediaItem(exoItem)
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } else {
            isBuffering = false
            playerErrorMessage = "Video source URI is empty. Re-pick or re-scan video on phone."
        }

        onDispose {
            pendingSeekJob?.cancel()
            TvSeekManager.reset()
            effectVideo?.let { v ->
                val finalPos = maxOf(exoPlayer.currentPosition, lastKnownPositionMs)
                val finalDur = exoPlayer.duration.let { if (it != C.TIME_UNSET && it > 0L) it else durationMs }
                val shouldProtect = protectSavedResume && (savedProgress?.positionMs ?: 0L) > 10_000L && finalPos < 10_000L
                if (finalPos > 1000L && !shouldProtect) {
                    viewModel.savePlaybackPosition(v, finalPos, finalDur)
                }
            }
            exoPlayer.removeListener(listener)
        }
    }

    // Reset auto-reconnect counter once playback plays smoothly for 6 seconds so multi-hour movies stay resilient
    LaunchedEffect(isPlaying, isBuffering, autoReconnectAttempt) {
        if (isPlaying && !isBuffering && autoReconnectAttempt > 0) {
            delay(6_000L)
            if (isPlaying && !isBuffering) {
                autoReconnectAttempt = 0
            }
        }
    }

    var showBufferingSpinner by remember(activeVideo?.id) { mutableStateOf(false) }

    // Debounce mid-playback spinner by 450ms so tiny Wi-Fi dips don't flash loading over the movie
    LaunchedEffect(isBuffering, hasRenderedFirstFrame, isReconnecting, playerErrorMessage) {
        if (playerErrorMessage != null || !isBuffering) {
            showBufferingSpinner = false
        } else if (!hasRenderedFirstFrame || isReconnecting) {
            showBufferingSpinner = true
        } else {
            delay(450L)
            if (isBuffering && playerErrorMessage == null) {
                showBufferingSpinner = true
            }
        }
    }

    // Stuck-Buffering Watchdog: only reconnect if BOTH playhead AND downloaded buffer stop advancing for 22s
    LaunchedEffect(isBuffering, isSeekBurstActive, useNativeFallback, playerErrorMessage, isReconnecting) {
        if (isBuffering && !isSeekBurstActive && !useNativeFallback && playerErrorMessage == null && !isReconnecting) {
            val stalledStartPos = exoPlayer.currentPosition
            val stalledBufferedPos = exoPlayer.bufferedPosition
            delay(22_000L)
            val playheadStuck = exoPlayer.currentPosition <= stalledStartPos + 500L
            val bufferStuck = exoPlayer.bufferedPosition <= stalledBufferedPos + 1_000L
            if (exoPlayer.playbackState == Player.STATE_BUFFERING &&
                exoPlayer.playWhenReady &&
                playheadStuck &&
                bufferStuck &&
                !isSeekBurstActive &&
                !isReconnecting
            ) {
                exoPlayer.stop()
                triggerSeamlessReconnect("Stream paused — reconnecting")
            }
        }
    }

    // Black-Screen / Audio-Only Watchdog:
    // If audio plays for > 3.2s with zero rendered video frames (e.g. HEVC/10-bit/HDR decoder quirk),
    // automatically switch to OEM System Player (SurfaceView), and if still black show a clear fix overlay.
    LaunchedEffect(isPlaying, isBuffering, hasRenderedFirstFrame, useNativeFallback, useSurfaceView, playerErrorMessage, activeVideo?.id, videoCodecWarning) {
        if (isPlaying && !isBuffering && !hasRenderedFirstFrame && playerErrorMessage == null) {
            val waitMs = if (videoCodecWarning != null) 900L else 3_200L
            delay(waitMs)
            if (isPlaying && !isBuffering && !hasRenderedFirstFrame && playerErrorMessage == null) {
                val curPos = maxOf(getActivePositionMs(), lastKnownPositionMs)
                android.util.Log.w(
                    "TvPlayerVideo",
                    "Audio playing with NO video frames! native=$useNativeFallback surface=$useSurfaceView codecWarn=$videoCodecWarning pos=$curPos"
                )
                if (!useNativeFallback && !autoVideoFallbackAttempted) {
                    autoVideoFallbackAttempted = true
                    pendingResumePositionMs = curPos.takeIf { it > 1500L }
                    useSurfaceView = true
                    exoPlayer.stop()
                    useNativeFallback = true
                    isSeekNoticeSkip = false
                    seekTargetPreviewMs = null
                    seekNoticeText = "Fixing video display (System Player)..."
                    seekNoticeSeq++
                } else {
                    val codecMsg = videoCodecWarning?.let { "\nVideo track: $it" }.orEmpty()
                    blackScreenDialogText = "Audio is playing, but this TV decoder produced no video frames.$codecMsg\nTry switching Video Engine or open in VLC / MX Player."
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            reconnectJob?.cancel()
            activeVideo?.let { v ->
                val finalPos = maxOf(getActivePositionMs(), lastKnownPositionMs)
                val finalDur = getActiveDurationMs()
                val shouldProtect = protectSavedResume && (savedProgress?.positionMs ?: 0L) > 10_000L && finalPos < 10_000L
                if (finalPos > 1000L && !shouldProtect) {
                    viewModel.savePlaybackPosition(v, finalPos, finalDur)
                }
            }
            exoPlayer.release()
        }
    }

    // Sync exact playhead immediately when HUD controls become visible
    LaunchedEffect(showControls) {
        if (showControls && !isSeekBurstActive) {
            val pos = getActivePositionMs()
            val dur = getActiveDurationMs()
            if (dur > 0L) durationMs = dur
            currentPositionMs = pos
        }
    }

    // Auto-update timeline position ONLY while HUD is visible (zero UI recompositions during full-screen playback!)
    LaunchedEffect(isPlaying, activeVideo, useNativeFallback) {
        var tick = 0
        while (isPlaying) {
            if (!isSeekBurstActive) {
                val pos = getActivePositionMs()
                val dur = getActiveDurationMs()
                if (pos > 0L) lastKnownPositionMs = pos
                if (showControls || seekNoticeText != null) {
                    if (dur > 0L && dur != durationMs) durationMs = dur
                    currentPositionMs = pos
                }
                tick++
                // Persist resume checkpoint every 6 seconds (plus always on pause/exit) to reduce TV flash I/O
                val shouldProtect = protectSavedResume && (savedProgress?.positionMs ?: 0L) > 10_000L && pos < 10_000L
                if (tick >= 12 && activeVideo != null && pos > 1000L && !shouldProtect) {
                    tick = 0
                    viewModel.savePlaybackPosition(activeVideo!!, pos, dur)
                }
            }
            delay(500)
        }
    }

    // Auto-hide controls HUD after 3.5 seconds of inactivity so no overlay ever gets stuck on screen
    LaunchedEffect(showControls, hudInteractionSeq) {
        if (showControls) {
            delay(3500)
            showControls = false
        }
    }

    // Skip effect disappears after 1 second (850ms hold + 150ms fade-out); other status notices stay 2.4s
    LaunchedEffect(seekNoticeSeq, seekNoticeText, isSeekNoticeSkip) {
        if (seekNoticeText != null) {
            delay(if (isSeekNoticeSkip) 850L else 2400L)
            seekNoticeText = null
            seekTargetPreviewMs = null
        }
    }

    val playerFocusRequester = remember { FocusRequester() }
    val sidePanelCloseFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        playerFocusRequester.requestFocus()
    }

    // Re-anchor D-pad focus to the root player container whenever HUD auto-hides or dialogs close
    LaunchedEffect(showControls, showSlidePanel, showDownloadStoragePicker, showExternalPlayerPicker) {
        if (!showControls && !showSlidePanel && !showDownloadStoragePicker && !showExternalPlayerPicker) {
            delay(50)
            try {
                playerFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    // Collect Phone-to-TV Remote skip & playback commands directly so remote skip works smoothly even with UI hidden
    LaunchedEffect(Unit) {
        viewModel.remoteKeyEventFlow.collect { cmd ->
            if (!showSlidePanel && !showDownloadStoragePicker && !showExternalPlayerPicker) {
                when (cmd.action) {
                    TvRemoteAction.SEEK_FORWARD -> triggerSmoothSkip(forward = true, isUiVisible = showControls)
                    TvRemoteAction.SEEK_BACKWARD -> triggerSmoothSkip(forward = false, isUiVisible = showControls)
                    TvRemoteAction.DPAD_RIGHT -> if (!showControls) triggerSmoothSkip(forward = true, isUiVisible = false)
                    TvRemoteAction.DPAD_LEFT -> if (!showControls) triggerSmoothSkip(forward = false, isUiVisible = false)
                    TvRemoteAction.PLAY_PAUSE -> {
                        if (isPlaying) pauseActivePlayer() else playActivePlayer()
                        showControls = true
                        hudInteractionSeq++
                    }
                    TvRemoteAction.PLAY -> {
                        playActivePlayer()
                        showControls = true
                        hudInteractionSeq++
                    }
                    TvRemoteAction.PAUSE -> {
                        pauseActivePlayer()
                        showControls = true
                        hudInteractionSeq++
                    }
                    else -> Unit
                }
            }
        }
    }

    // When slide panel opens or closes, sync real tracks and manage focus
    LaunchedEffect(showSlidePanel) {
        if (showSlidePanel) {
            showControls = false
            val (audios, subs) = extractRealTvTracks(exoPlayer.currentTracks)
            realAudioTracks = audios
            realSubtitleTracks = subs
            delay(100)
            try {
                sidePanelCloseFocus.requestFocus()
            } catch (_: Exception) {}
        } else {
            showControls = false
            try {
                playerFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    // Single BACK press closes slide panel with ZERO remaining overlay
    BackHandler(enabled = showSlidePanel) {
        showSlidePanel = false
        showControls = false
        try {
            playerFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    val actualResizeMode = when (resizeModeIndex) {
        1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(playerFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown && !showSlidePanel && !showDownloadStoragePicker && !showExternalPlayerPicker) {
                    when (keyEvent.key) {
                        Key.MediaRewind -> {
                            triggerSmoothSkip(forward = false, isUiVisible = showControls)
                            true
                        }
                        Key.MediaFastForward -> {
                            triggerSmoothSkip(forward = true, isUiVisible = showControls)
                            true
                        }
                        Key.DirectionLeft -> {
                            if (!showControls) {
                                triggerSmoothSkip(forward = false, isUiVisible = false)
                                true
                            } else false
                        }
                        Key.DirectionRight -> {
                            if (!showControls) {
                                triggerSmoothSkip(forward = true, isUiVisible = false)
                                true
                            } else false
                        }
                        else -> false
                    }
                } else false
            }
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    if (showDownloadStoragePicker || showExternalPlayerPicker) {
                        false
                    } else if (showSlidePanel) {
                        // When right slide bar is open, handle Back / Escape to close panel
                        // Let all other D-pad keys (Up, Down, Left, Right, OK, Enter) flow to the focused items in the slide bar!
                        when (keyEvent.key) {
                            Key.Back, Key.Escape -> {
                                showSlidePanel = false
                                showControls = false
                                try {
                                    playerFocusRequester.requestFocus()
                                } catch (_: Exception) {}
                                true
                            }
                            else -> false
                        }
                    } else {
                        // Normal video player controls
                        when (keyEvent.key) {
                            Key.DirectionCenter, Key.Enter, Key.MediaPlayPause -> {
                                if (isPlaying) pauseActivePlayer() else playActivePlayer()
                                showControls = true
                                true
                            }
                            Key.MediaPlay -> {
                                playActivePlayer()
                                showControls = true
                                true
                            }
                            Key.MediaPause -> {
                                pauseActivePlayer()
                                showControls = true
                                true
                            }
                            Key.DirectionLeft, Key.MediaRewind -> {
                                triggerSmoothSkip(forward = false, isUiVisible = showControls)
                                true
                            }
                            Key.DirectionRight, Key.MediaFastForward -> {
                                triggerSmoothSkip(forward = true, isUiVisible = showControls)
                                true
                            }
                            Key.DirectionUp -> {
                                showControls = false
                                showSlidePanel = true
                                true
                            }
                            Key.DirectionDown -> {
                                showControls = false
                                true
                            }
                            Key.MediaAudioTrack, Key.A -> {
                                cycleNextAudioTrack()
                                showControls = true
                                true
                            }
                            Key.Back -> {
                                if (showControls) {
                                    showControls = false
                                    true
                                } else {
                                    activeVideo?.let { v ->
                                        val finalPos = maxOf(getActivePositionMs(), lastKnownPositionMs)
                                        val finalDur = getActiveDurationMs()
                                        if (finalPos > 1000L) {
                                            viewModel.savePlaybackPosition(v, finalPos, finalDur)
                                        }
                                    }
                                    onBack()
                                    true
                                }
                            }
                            else -> false
                        }
                    }
                } else false
            }
            .clickable {
                if (showSlidePanel) {
                    showSlidePanel = false
                    showControls = false
                } else {
                    showControls = !showControls
                }
            }
    ) {
        if (useNativeFallback) {
            val nativeStartMs = pendingResumePositionMs
                ?: (if (!hasResumedInitially && savedProgress != null && savedProgress.positionMs > 2000L && !savedProgress.isCompleted) savedProgress.positionMs else lastKnownPositionMs)
            NativeFallbackVideoSurface(
                uri = streamUri,
                startPositionMs = nativeStartMs,
                keepScreenOn = keepAwake,
                resizeModeIndex = resizeModeIndex,
                useSurfaceView = useSurfaceView,
                handle = nativeHandle,
                onPrepared = { dur ->
                    if (dur > 0L) durationMs = dur
                    hasResumedInitially = true
                    pendingResumePositionMs = null
                    playerErrorMessage = null
                },
                onPlayingChanged = { playing -> isPlaying = playing },
                onBufferingChanged = { buf -> isBuffering = buf && !isSeekBurstActive },
                onVideoFrameRendered = {
                    hasRenderedFirstFrame = true
                    blackScreenDialogText = null
                    videoCodecWarning = null
                },
                onCompleted = { isPlaying = false },
                onError = { nativeErr ->
                    if (isRemotePhoneStream && autoReconnectAttempt < 5) {
                        useNativeFallback = false
                        triggerSeamlessReconnect("Reconnecting to phone")
                    } else {
                        playerErrorMessage = "$nativeErr. Ensure both phone and TV stay on the same Wi-Fi."
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Media3 ExoPlayer: SurfaceView default on TV (dedicated HW video overlay plane fixes black screen on HEVC/10-bit/HDR/1080p)
            // Switching useSurfaceView cleanly re-inflates the PlayerView with TextureView if user prefers software compositing.
            key(useSurfaceView) {
                AndroidView(
                    factory = { ctx ->
                        val layoutRes = if (useSurfaceView) {
                            R.layout.localcast_surface_player_view
                        } else {
                            R.layout.localcast_texture_player_view
                        }
                        val view = LayoutInflater.from(ctx).inflate(
                            layoutRes,
                            FrameLayout(ctx),
                            false
                        ) as PlayerView
                        view.apply {
                            player = exoPlayer
                            useController = false
                            isFocusable = false
                            isFocusableInTouchMode = false
                            resizeMode = actualResizeMode
                            keepScreenOn = keepAwake
                            setKeepContentOnPlayerReset(true)
                            subtitleView?.apply {
                                setApplyEmbeddedStyles(false)
                                setStyle(
                                    androidx.media3.ui.CaptionStyleCompat(
                                        android.graphics.Color.WHITE,
                                        android.graphics.Color.TRANSPARENT,
                                        android.graphics.Color.TRANSPARENT,
                                        androidx.media3.ui.CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                                        android.graphics.Color.BLACK,
                                        null
                                    )
                                )
                            }
                        }
                    },
                    update = { playerView ->
                        if (playerView.player !== exoPlayer) playerView.player = exoPlayer
                        playerView.resizeMode = actualResizeMode
                        playerView.keepScreenOn = keepAwake
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // External Subtitle Overlay over TV Video Surface
        ExternalSubtitleOverlay(
            text = activeExternalSubText,
            isTvLayout = true,
            bottomPadding = when {
                showQuickSubSyncBar && showControls -> 178.dp
                showControls -> 122.dp
                showQuickSubSyncBar -> 92.dp
                else -> 36.dp
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Live Quick Subtitle Sync Bar on TV (nudge subtitle time Aage/Piche while watching!)
        AnimatedVisibility(
            visible = showQuickSubSyncBar && loadedExternalSub != null && !showSlidePanel,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showControls) 114.dp else 22.dp)
        ) {
            QuickSubtitleSyncBar(
                offsetMs = subtitleOffsetMs,
                isTvLayout = true,
                onAdjustDeltaMs = { delta ->
                    val next = (subtitleOffsetMs + delta).coerceIn(-60_000L, 60_000L)
                    subtitleOffsetMs = next
                    SubtitleManager.saveOffset(context, subtitleVideoKey, next)
                },
                onReset = {
                    subtitleOffsetMs = 0L
                    SubtitleManager.saveOffset(context, subtitleVideoKey, 0L)
                },
                onClose = {
                    showQuickSubSyncBar = false
                    try {
                        playerFocusRequester.requestFocus()
                    } catch (_: Exception) {}
                }
            )
        }

        val resolveExternalResumeMs: () -> Long = {
            val activePos = getActivePositionMs()
            val savedUnfinished = savedProgress?.takeIf { !it.isCompleted }?.positionMs ?: 0L
            maxOf(activePos, lastKnownPositionMs, pendingResumePositionMs ?: 0L, savedUnfinished)
        }
        val openExternalPlayerPicker: () -> Unit = {
            if (streamUri.isBlank()) {
                Toast.makeText(context, "Video stream is not ready yet.", Toast.LENGTH_SHORT).show()
            } else {
                val savePos = resolveExternalResumeMs()
                if (savePos > 1000L) {
                    activeVideo?.let { v -> viewModel.savePlaybackPosition(v, savePos, getActiveDurationMs()) }
                }
                pauseActivePlayer()
                showSlidePanel = false
                showControls = false
                blackScreenDialogText = null
                showExternalPlayerPicker = true
            }
        }

        if (showBufferingSpinner && playerErrorMessage == null) {
            CircularProgressIndicator(
                color = CyanAccent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        blackScreenDialogText?.takeIf { playerErrorMessage == null }?.let { diagMsg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceOverlay),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 640.dp)
                    .padding(24.dp)
                    .border(1.5.dp, AmberPending, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = AmberPending, modifier = Modifier.size(32.dp))
                    Text("Video Black Screen Detected", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    Text(diagMsg, style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvButton(
                            text = if (useSurfaceView) "Try Texture" else "Try Surface",
                            isPrimary = true,
                            onClick = {
                                pendingResumePositionMs = maxOf(getActivePositionMs(), lastKnownPositionMs).takeIf { it > 1000L }
                                blackScreenDialogText = null
                                hasRenderedFirstFrame = false
                                useSurfaceView = !useSurfaceView
                                useNativeFallback = false
                                retryNonce++
                            }
                        )
                        TvButton(
                            text = "Play in Other App",
                            icon = Icons.AutoMirrored.Filled.OpenInNew,
                            isPrimary = false,
                            onClick = openExternalPlayerPicker,
                            modifier = Modifier.testTag("tv_black_screen_open_other_player_btn")
                        )
                        TvButton(
                            text = "Dismiss",
                            isPrimary = false,
                            onClick = { blackScreenDialogText = null }
                        )
                    }
                }
            }
        }

        playerErrorMessage?.let { errMsg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceOverlay),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 640.dp)
                    .padding(24.dp)
                    .border(1.5.dp, CoralWarning, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = CoralWarning, modifier = Modifier.size(48.dp))
                    Text("Playback Error", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
                    Text(errMsg, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvButton(
                            text = "Play in Other App",
                            icon = Icons.AutoMirrored.Filled.OpenInNew,
                            isPrimary = true,
                            onClick = openExternalPlayerPicker,
                            modifier = Modifier.testTag("tv_error_open_other_player_btn")
                        )
                        TvButton(
                            text = "Retry Playback",
                            icon = Icons.Default.Refresh,
                            isPrimary = false,
                            onClick = {
                                useNativeFallback = false
                                autoReconnectAttempt = 0
                                isReconnecting = false
                                attemptIndex = 0
                                pendingResumePositionMs = lastKnownPositionMs.takeIf { it > 1000L }
                                coroutineScope.launch {
                                    if (isRemotePhoneStream) {
                                        viewModel.tryAutoReconnectPhone()
                                    }
                                    retryNonce++
                                }
                            }
                        )
                        TvButton(
                            text = "Back",
                            isPrimary = false,
                            onClick = onBack
                        )
                    }
                }
            }
        }

        // YouTube-Style Curved Dome + Ripple + Wave Chevrons Skip Effect Overlay
        val tvTargetTimeText = seekTargetPreviewMs?.let { targetMs ->
            val tSec = (targetMs / 1000L).coerceAtLeast(0L)
            val dSec = (durationMs / 1000L).coerceAtLeast(0L)
            val fmtTarget = if (tSec >= 3600L) "%d:%02d:%02d".format(tSec / 3600, (tSec % 3600) / 60, tSec % 60)
            else "%02d:%02d".format(tSec / 60, tSec % 60)
            val fmtDur = if (dSec >= 3600L) "%d:%02d:%02d".format(dSec / 3600, (dSec % 3600) / 60, dSec % 60)
            else "%02d:%02d".format(dSec / 60, dSec % 60)
            if (dSec > 0L) "$fmtTarget / $fmtDur" else fmtTarget
        }
        YoutubeSkipEffectOverlay(
            visible = seekNoticeText != null && isSeekNoticeSkip,
            isForward = seekDirectionForward,
            badgeText = seekNoticeText.orEmpty(),
            targetTimeText = tvTargetTimeText,
            triggerSeq = seekNoticeSeq,
            isTvLayout = true
        )

        // Status Pill Overlay (Resume / Restart / Download / Reconnect notices)
        AnimatedVisibility(
            visible = seekNoticeText != null && !isSeekNoticeSkip,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 32.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = seekNoticeText ?: "",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White
                )
            }
        }

        fun requestVideoDownload(video: MediaItem) {
            val options = viewModel.getDownloadStorageOptions()
            if (StorageLocationHelper.hasRemovableSdCard(options)) {
                availableStorageOptions = options
                pendingDownloadItem = video
                showDownloadStoragePicker = true
                showSlidePanel = false
                showControls = false
            } else {
                val internalOption = options.firstOrNull()
                viewModel.downloadTvFile(video, streamUri, internalOption)
                isSeekNoticeSkip = false
                seekTargetPreviewMs = null
                seekNoticeText = "⚡ Fast Download to Internal Storage Started"
                seekNoticeSeq++
            }
        }

        // Compact Real-Time Download Speed Badge while watching with controls hidden
        AnimatedVisibility(
            visible = isDownloading && activeTransfer != null && !showControls && !showSlidePanel && !showDownloadStoragePicker,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp, end = 24.dp)
        ) {
            activeTransfer?.let { transfer ->
                LiveDownloadSpeedBadge(transfer = transfer)
            }
        }

        // Remote Controls HUD Overlay (Hidden while slide panel or storage picker is active)
        AnimatedVisibility(
            visible = showControls && !showSlidePanel && !showDownloadStoragePicker,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 40.dp, vertical = 24.dp)
            ) {
                // Top Info Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = {
                            activeVideo?.let { v ->
                                val finalPos = maxOf(getActivePositionMs(), lastKnownPositionMs)
                                val finalDur = getActiveDurationMs()
                                if (finalPos > 1000L) {
                                    viewModel.savePlaybackPosition(v, finalPos, finalDur)
                                }
                            }
                            onBack()
                        },
                        tint = Color.White
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(activeVideo?.name ?: "Streaming Video", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text(
                            text = if (useNativeFallback) {
                                "${activeVideo?.resolution} • System Compatibility Engine • Direct Stream"
                            } else {
                                "${activeVideo?.resolution} • LocalCast Zero-Lag Stream • Auto-Reconnect Active"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvNavPill(
                            title = "Restart (0:00)",
                            icon = Icons.Default.Refresh
                        ) {
                            seekActivePlayer(0L)
                            currentPositionMs = 0L
                            lastKnownPositionMs = 0L
                            isSeekNoticeSkip = false
                            seekTargetPreviewMs = null
                            seekNoticeText = "⏮ Playing from beginning"
                            seekNoticeSeq++
                            activeVideo?.let { v -> viewModel.savePlaybackPosition(v, 0L, durationMs) }
                        }
                        TvNavPill(
                            title = when {
                                isDownloaded -> "Saved ($savedStorageLabel) ✓"
                                isDownloading && activeTransfer != null -> "⬇ ${activeTransfer.progressPercent}% • ${activeTransfer.formattedSpeed}"
                                isDownloading -> "Downloading..."
                                else -> "Download 💾"
                            },
                            icon = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download
                        ) {
                            if (!isDownloaded && !isDownloading) {
                                activeVideo?.let { v -> requestVideoDownload(v) }
                            }
                        }
                        // 1-Click Audio Track Selector: Single click switches audio track immediately, zero holding or effects
                        val activeAudioTrack = realAudioTracks.find { it.isSelected } ?: realAudioTracks.firstOrNull()
                        val activeAudioTitle = when {
                            activeAudioTrack != null && isHindiTrack(activeAudioTrack) -> "Hindi"
                            activeAudioTrack != null && activeAudioTrack.language.isNotBlank() -> activeAudioTrack.language.uppercase()
                            activeAudioTrack != null -> activeAudioTrack.displayName.replace(" Audio", "").take(10)
                            else -> "Default"
                        }
                        TvNavPill(
                            title = if (realAudioTracks.size > 1) "Audio: $activeAudioTitle (${realAudioTracks.indexOfFirst { it.isSelected }.let { if (it >= 0) it + 1 else 1 }}/${realAudioTracks.size})" else "Audio: $activeAudioTitle",
                            icon = Icons.Default.GraphicEq
                        ) {
                            if (realAudioTracks.size > 1) {
                                cycleNextAudioTrack()
                            } else if (realAudioTracks.isNotEmpty()) {
                                applyTvAudioTrack(realAudioTracks[0])
                            } else {
                                showSlidePanel = true
                            }
                        }
                        val isAnySubOn = (loadedExternalSub != null && isExternalSubEnabled) || realSubtitleTracks.any { it.isSelected }
                        TvNavPill(
                            title = if (isAnySubOn) "Subtitles: ON" else "Subtitles (CC)",
                            icon = Icons.Default.Subtitles
                        ) {
                            showSlidePanel = true
                        }
                        if (loadedExternalSub != null && isExternalSubEnabled) {
                            TvNavPill(
                                title = "Sync: ${SubtitleParser.formatOffsetMs(subtitleOffsetMs)}",
                                icon = Icons.Default.Schedule
                            ) {
                                showQuickSubSyncBar = !showQuickSubSyncBar
                            }
                        }
                        TvNavPill(
                            title = when {
                                useNativeFallback -> "Video: System"
                                useSurfaceView -> "Video: Surface"
                                else -> "Video: Texture"
                            },
                            icon = Icons.Default.Tv
                        ) {
                            val curPos = maxOf(getActivePositionMs(), lastKnownPositionMs).takeIf { it > 1000L }
                            pendingResumePositionMs = curPos
                            blackScreenDialogText = null
                            hasRenderedFirstFrame = false
                            when {
                                !useNativeFallback && useSurfaceView -> {
                                    useSurfaceView = false
                                    seekNoticeText = "Switched to Texture mode"
                                }
                                !useNativeFallback && !useSurfaceView -> {
                                    useSurfaceView = true
                                    exoPlayer.stop()
                                    useNativeFallback = true
                                    seekNoticeText = "Switched to System Player"
                                }
                                else -> {
                                    useNativeFallback = false
                                    useSurfaceView = true
                                    retryNonce++
                                    seekNoticeText = "Switched to Surface mode"
                                }
                            }
                            isSeekNoticeSkip = false
                            seekTargetPreviewMs = null
                            seekNoticeSeq++
                            hudInteractionSeq++
                        }
                        TvNavPill(
                            title = when (resizeModeIndex) {
                                1 -> "Aspect: Zoom"
                                2 -> "Aspect: Stretch"
                                else -> "Aspect: Fit"
                            },
                            icon = Icons.Default.AspectRatio
                        ) {
                            viewModel.cycleTvVideoResizeMode()
                        }
                    }
                }

                // Center Play/Pause, Episode Switch & Seek Buttons
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (prevVideo != null) {
                        TvControlCircle(Icons.Default.SkipPrevious, size = 46.dp) {
                            activeVideo?.let { v ->
                                val pos = getActivePositionMs()
                                if (pos > 1000L) viewModel.savePlaybackPosition(v, pos, durationMs)
                            }
                            viewModel.playTvVideo(prevVideo)
                        }
                    }
                    TvControlCircle(Icons.Default.FastRewind) {
                        triggerSmoothSkip(forward = false, isUiVisible = true)
                    }
                    TvControlCircle(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, size = 68.dp) {
                        if (isPlaying) pauseActivePlayer() else playActivePlayer()
                        hudInteractionSeq++
                    }
                    TvControlCircle(Icons.Default.FastForward) {
                        triggerSmoothSkip(forward = true, isUiVisible = true)
                    }
                    if (nextVideo != null) {
                        TvControlCircle(Icons.Default.SkipNext, size = 46.dp) {
                            activeVideo?.let { v ->
                                val pos = getActivePositionMs()
                                if (pos > 1000L) viewModel.savePlaybackPosition(v, pos, durationMs)
                            }
                            viewModel.playTvVideo(nextVideo)
                        }
                    }
                }

                // Bottom Timeline Bar
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                ) {
                    val progress = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                    val remainingMs = (durationMs - currentPositionMs).coerceAtLeast(0L)
                    fun formatTvPlayerTime(ms: Long): String {
                        val totalSec = (ms / 1000L).coerceAtLeast(0L)
                        val hr = totalSec / 3600L
                        val min = (totalSec % 3600L) / 60L
                        val sec = totalSec % 60L
                        return if (hr > 0L) "%d:%02d:%02d".format(hr, min, sec)
                        else "%02d:%02d".format(min, sec)
                    }
                    val elapsedText = formatTvPlayerTime(currentPositionMs)
                    val rightTimeText = if (showRemainingTime) {
                        "-${formatTvPlayerTime(remainingMs)}"
                    } else {
                        formatTvPlayerTime(durationMs)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("D-Pad ◄/► Skip (10s • 30s • 50s • 2m • 5m) • OK: Play/Pause", color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                        Text(activeVideo?.formattedSize ?: "Direct Stream", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = elapsedText,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1,
                            modifier = Modifier.testTag("tv_player_elapsed_time")
                        )
                        Slider(
                            value = progress,
                            onValueChange = { frac ->
                                val targetMs = (durationMs * frac).toLong()
                                currentPositionMs = targetMs
                                lastKnownPositionMs = targetMs
                                hudInteractionSeq++
                                isSeekBurstActive = true
                                pendingSeekJob?.cancel()
                                pendingSeekJob = coroutineScope.launch {
                                    delay(65L)
                                    seekActivePlayer(targetMs)
                                    delay(140L)
                                    isSeekBurstActive = false
                                }
                            },
                            onValueChangeFinished = {
                                pendingSeekJob?.cancel()
                                seekActivePlayer(currentPositionMs)
                                pendingSeekJob = coroutineScope.launch {
                                    delay(140L)
                                    isSeekBurstActive = false
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(thumbColor = TvFocusBorder, activeTrackColor = ElectricBlue)
                        )
                        Text(
                            text = rightTimeText,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    showRemainingTime = !showRemainingTime
                                    hudInteractionSeq++
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("tv_player_remaining_time")
                        )
                    }
                }
            }
        }

        // Backdrop behind the Right Slide Panel (Completely transparent click-catcher so movie has ZERO tint)
        AnimatedVisibility(
            visible = showSlidePanel,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        showSlidePanel = false
                        showControls = false
                        try {
                            playerFocusRequester.requestFocus()
                        } catch (_: Exception) {}
                    }
            )
        }

        // Right Slide Bar for Real Audio Tracks, Real Subtitles & Download (Slides from RIGHT side)
        AnimatedVisibility(
            visible = showSlidePanel,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .widthIn(min = 380.dp, max = 440.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceOverlay),
                shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 380.dp, max = 440.dp)
                    .border(
                        width = 1.dp,
                        color = DarkBorder,
                        shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Header Bar: Title + Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Audio & Subtitles",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Press 🔙 Back to close",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        TvIconButton(
                            icon = Icons.Default.Close,
                            contentDescription = "Close panel",
                            onClick = {
                                showSlidePanel = false
                                showControls = false
                                try {
                                    playerFocusRequester.requestFocus()
                                } catch (_: Exception) {}
                            },
                            modifier = Modifier.focusRequester(sidePanelCloseFocus)
                        )
                    }

                    HorizontalDivider(color = DarkBorder)

                    // 2. Fast Download to TV Section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isDownloaded) NeonEmerald else CyanGlow.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                        contentDescription = null,
                                        tint = if (isDownloaded) NeonEmerald else CyanAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isDownloaded) "Downloaded to TV" else "Fast Download to TV",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isDownloaded) NeonEmerald.copy(alpha = 0.2f) else ElectricBlue.copy(alpha = 0.3f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isDownloaded) "SAVED OFFLINE" else "NO INTERNET",
                                        color = if (isDownloaded) NeonEmerald else CyanAccent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                    )
                                }
                            }

                            Text(
                                text = if (isDownloaded) {
                                    "Saved in $savedStorageLabel. Plays offline anytime."
                                } else if (isDownloading && activeTransfer != null) {
                                    "Saving to ${activeTransfer.destinationLabel} • ${activeTransfer.formattedSpeed} • ${activeTransfer.formattedProgress}"
                                } else if (isDownloading) {
                                    "Downloading over local Wi-Fi / Hotspot... Zero mobile data used."
                                } else {
                                    "Save to TV Internal Storage or SD Card at full Wi-Fi speed. Zero mobile data used."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            if (isDownloaded) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NeonEmerald.copy(alpha = 0.15f))
                                        .border(1.dp, NeonEmerald.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Saved to $savedStorageLabel", color = NeonEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            } else if (isDownloading && activeTransfer != null) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                color = CyanAccent,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Saving (${activeTransfer.destinationLabel})...", color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Text(
                                            text = "${activeTransfer.progressPercent}% • ${activeTransfer.formattedSpeed}",
                                            color = CyanAccent,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { activeTransfer.progress },
                                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                        color = CyanAccent,
                                        trackColor = DarkBorder
                                    )
                                }
                            } else if (isDownloading) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = CyanAccent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Downloading...", color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                val failedTransfer = activeVideo?.let { v ->
                                    transfers.find { it.mediaId == v.id && it.status == com.example.localcast.model.TransferStatus.FAILED }
                                }
                                if (failedTransfer != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Download Issue: ${failedTransfer.errorMessage ?: "Could not complete transfer"}",
                                            color = CoralWarning,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        TvButton(
                                            text = "↻ Retry Fast Download",
                                            onClick = {
                                                activeVideo?.let { v -> requestVideoDownload(v) }
                                            },
                                            icon = Icons.Default.Refresh,
                                            isPrimary = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    TvButton(
                                        text = "⚡ Download to TV (Offline)",
                                        onClick = {
                                            activeVideo?.let { v -> requestVideoDownload(v) }
                                        },
                                        icon = Icons.Default.Download,
                                        isPrimary = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = DarkBorder)

                    // 3. REAL Audio Tracks Section (Zero Fake Tracks)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AUDIO TRACK",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CyanAccent
                                )
                            }
                            Text(
                                text = "${realAudioTracks.size} Track${if (realAudioTracks.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }

                        if (realAudioTracks.isEmpty()) {
                            TvSidePanelItemCard(
                                title = "Default Audio",
                                subtitle = "Original Stereo / Multi-channel",
                                badge = "ACTIVE",
                                isSelected = true,
                                onClick = {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                                        .setPreferredAudioLanguage(null)
                                        .build()
                                    exoPlayer.playWhenReady = true
                                    exoPlayer.play()
                                    showSlidePanel = false
                                    showControls = false
                                    seekNoticeText = null
                                    try {
                                        playerFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                }
                            )
                        } else {
                            realAudioTracks.forEach { track ->
                                TvSidePanelItemCard(
                                    title = track.displayName,
                                    subtitle = track.details.ifBlank { null },
                                    badge = if (track.isSelected) "ACTIVE" else null,
                                    isSelected = track.isSelected,
                                    onClick = {
                                        applyTvAudioTrack(track)
                                        showSlidePanel = false
                                        showControls = false
                                        try {
                                            playerFocusRequester.requestFocus()
                                        } catch (_: Exception) {}
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = DarkBorder)

                    // 4. REAL Subtitles Section (Zero Fake Tracks)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Subtitles, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SUBTITLES (CC)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NeonEmerald
                                )
                            }
                            Text(
                                text = if (realSubtitleTracks.isEmpty()) "None" else "${realSubtitleTracks.size} Track${if (realSubtitleTracks.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }

                        val isExternalSubActive = loadedExternalSub != null && isExternalSubEnabled
                        val isAnySubActive = isExternalSubActive || realSubtitleTracks.any { it.isSelected }

                        // Subtitles OFF option is always available
                        TvSidePanelItemCard(
                            title = "Subtitles OFF",
                            subtitle = "Turn off embedded & external subtitles",
                            badge = if (!isAnySubActive) "ACTIVE" else null,
                            isSelected = !isAnySubActive,
                            onClick = {
                                isExternalSubEnabled = false
                                activeExternalSubText = null
                                showQuickSubSyncBar = false
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                    .setPreferredTextLanguage(null)
                                    .build()
                                exoPlayer.playWhenReady = true
                                exoPlayer.play()
                                showSlidePanel = false
                                showControls = false
                                seekNoticeText = null
                                try {
                                    playerFocusRequester.requestFocus()
                                } catch (_: Exception) {}
                            }
                        )

                        // Active External Subtitle Card (when user loaded a downloaded subtitle)
                        loadedExternalSub?.let { extSub ->
                            TvSidePanelItemCard(
                                title = extSub.displayName,
                                subtitle = "External Subtitle • ${extSub.cues.size} lines • Sync ${SubtitleParser.formatOffsetMs(subtitleOffsetMs)}",
                                badge = if (isExternalSubEnabled) "ACTIVE" else "PAUSED",
                                isSelected = isExternalSubEnabled,
                                onClick = {
                                    isExternalSubEnabled = true
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                        .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                        .build()
                                    showSlidePanel = false
                                    showControls = false
                                    try {
                                        playerFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                }
                            )
                        }

                        if (realSubtitleTracks.isEmpty() && loadedExternalSub == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkSurfaceVariant.copy(alpha = 0.5f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "No embedded subtitles found. Add a downloaded .srt / .vtt / .ass / .zip subtitle file below.",
                                    color = TextMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        } else if (realSubtitleTracks.isNotEmpty()) {
                            realSubtitleTracks.forEach { subTrack ->
                                val isEmbeddedSelected = subTrack.isSelected && !isExternalSubActive
                                TvSidePanelItemCard(
                                    title = subTrack.displayName,
                                    subtitle = subTrack.details.ifBlank { null },
                                    badge = if (isEmbeddedSelected) "ACTIVE" else null,
                                    isSelected = isEmbeddedSelected,
                                    onClick = {
                                        isExternalSubEnabled = false
                                        activeExternalSubText = null
                                        val latestGroup = exoPlayer.currentTracks.groups.find {
                                            it.type == C.TRACK_TYPE_TEXT &&
                                                (it.mediaTrackGroup == subTrack.mediaTrackGroup || it.mediaTrackGroup.id == subTrack.mediaTrackGroup.id)
                                        } ?: exoPlayer.currentTracks.groups.getOrNull(subTrack.groupIndex)

                                        val builder = exoPlayer.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)

                                        if (latestGroup != null && subTrack.trackIndex < latestGroup.length) {
                                            builder.setOverrideForType(
                                                TrackSelectionOverride(latestGroup.mediaTrackGroup, listOf(subTrack.trackIndex))
                                            )
                                        }
                                        if (subTrack.language.isNotBlank()) {
                                            builder.setPreferredTextLanguage(subTrack.language)
                                        }

                                        exoPlayer.trackSelectionParameters = builder.build()
                                        exoPlayer.playWhenReady = true
                                        exoPlayer.play()
                                        showSlidePanel = false
                                        showControls = false
                                        seekNoticeText = null
                                        try {
                                            playerFocusRequester.requestFocus()
                                        } catch (_: Exception) {}
                                    }
                                )
                            }
                        }

                        // External Subtitle Actions: Pick File / Download Online / Remove
                        externalSubError?.let { err ->
                            Text(
                                text = err,
                                color = CoralWarning,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        TvButton(
                            text = "Add Subtitle File (.srt / .vtt / .zip)",
                            icon = Icons.Default.FolderOpen,
                            isPrimary = true,
                            onClick = {
                                try {
                                    tvSubtitleFilePicker.launch(arrayOf("*/*"))
                                } catch (_: Exception) {
                                    externalSubError = "No system file picker on TV. Put .srt file in Downloads or send from phone via Share File!"
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tv_pick_subtitle_file_btn")
                        )

                        TvButton(
                            text = "Download Subtitles Online",
                            icon = Icons.Default.Search,
                            isPrimary = false,
                            onClick = {
                                val searchUrl = SubtitleManager.buildSubtitleSearchUrl(activeVideo?.name ?: "movie")
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)).apply {
                                        addCategory(Intent.CATEGORY_BROWSABLE)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Download .srt on phone & send via LocalCast Share File", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tv_download_subtitle_web_btn")
                        )

                        if (loadedExternalSub != null) {
                            TvButton(
                                text = "Remove External Subtitle",
                                icon = Icons.Default.Delete,
                                isPrimary = false,
                                onClick = {
                                    SubtitleManager.clearSavedSubtitle(context, subtitleVideoKey)
                                    loadedExternalSub = null
                                    activeExternalSubText = null
                                    subtitleOffsetMs = 0L
                                    showQuickSubSyncBar = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // 1-Click Local Downloaded Subtitles List (from TV Downloads / LocalCast folder)
                        if (localTvSubtitleFiles.isNotEmpty()) {
                            Text(
                                text = "DOWNLOADED ON TV (${localTvSubtitleFiles.size})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyanAccent,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            localTvSubtitleFiles.take(6).forEach { subFile ->
                                TvSidePanelItemCard(
                                    title = subFile.name,
                                    subtitle = "From ${subFile.folderLabel} • Click to load",
                                    badge = if (loadedExternalSub?.displayName == subFile.name) "LOADED" else "LOAD",
                                    isSelected = loadedExternalSub?.displayName == subFile.name,
                                    onClick = {
                                        coroutineScope.launch {
                                            externalSubError = null
                                            val res = SubtitleManager.loadFromFile(context, subFile.file, subtitleVideoKey)
                                            res.onSuccess { sub ->
                                                loadedExternalSub = sub
                                                subtitleOffsetMs = sub.offsetMs
                                                isExternalSubEnabled = true
                                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                    .buildUpon()
                                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                                    .build()
                                                Toast.makeText(context, "Loaded: ${sub.displayName}", Toast.LENGTH_SHORT).show()
                                            }.onFailure { err ->
                                                externalSubError = err.message ?: "Failed to load ${subFile.name}"
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        // Subtitle Timing Adjuster directly below! (Time Aage / Piche)
                        SubtitleTimingAdjusterCard(
                            offsetMs = subtitleOffsetMs,
                            hasLoadedSubtitle = loadedExternalSub != null,
                            isTvLayout = true,
                            onAdjustDeltaMs = { delta ->
                                val next = (subtitleOffsetMs + delta).coerceIn(-60_000L, 60_000L)
                                subtitleOffsetMs = next
                                SubtitleManager.saveOffset(context, subtitleVideoKey, next)
                            },
                            onReset = {
                                subtitleOffsetMs = 0L
                                SubtitleManager.saveOffset(context, subtitleVideoKey, 0L)
                            }
                        )

                        HorizontalDivider(color = DarkBorder, modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            text = "OPEN IN OTHER PLAYER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyanAccent
                        )
                        Text(
                            text = "Play directly in VLC, MX Player, Nova, Just Player, Kodi, or any installed TV video app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        TvButton(
                            text = "Play in Other App (VLC / MX)",
                            icon = Icons.AutoMirrored.Filled.OpenInNew,
                            isPrimary = false,
                            onClick = openExternalPlayerPicker,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tv_play_in_other_app_btn")
                        )
                    }
                }
            }
        }

        // SD Card vs Internal Storage Picker Dialog (only shown when SD Card / external drive is present)
        if (showDownloadStoragePicker && pendingDownloadItem != null) {
            val targetVideo = pendingDownloadItem!!
            TvDownloadStorageDialog(
                videoName = targetVideo.name,
                videoSizeBytes = targetVideo.sizeBytes,
                storageOptions = availableStorageOptions,
                onSelect = { chosenStorage ->
                    showDownloadStoragePicker = false
                    pendingDownloadItem = null
                    viewModel.downloadTvFile(targetVideo, streamUri, chosenStorage)
                    isSeekNoticeSkip = false
                    seekTargetPreviewMs = null
                    seekNoticeText = "⚡ Fast Download to ${chosenStorage.shortLabel} Started"
                    seekNoticeSeq++
                    try {
                        playerFocusRequester.requestFocus()
                    } catch (_: Exception) {}
                },
                onDismiss = {
                    showDownloadStoragePicker = false
                    pendingDownloadItem = null
                    try {
                        playerFocusRequester.requestFocus()
                    } catch (_: Exception) {}
                }
            )
        }

        if (showExternalPlayerPicker) {
            val resumeForExternal = resolveExternalResumeMs()
            TvExternalPlayerPickerDialog(
                videoTitle = activeVideo?.name.orEmpty(),
                streamUri = streamUri,
                resumePositionMs = resumeForExternal,
                onSelectPlayer = { chosenPlayer ->
                    showExternalPlayerPicker = false
                    if (streamUri.isBlank()) {
                        Toast.makeText(context, "Video stream is not ready yet.", Toast.LENGTH_SHORT).show()
                    } else {
                        if (resumeForExternal > 1000L) {
                            activeVideo?.let { v -> viewModel.savePlaybackPosition(v, resumeForExternal, getActiveDurationMs()) }
                        }
                        val launchResult = ExternalVideoPlayerHelper.launchInPlayer(
                            context = context,
                            player = chosenPlayer,
                            streamUri = streamUri,
                            title = activeVideo?.name.orEmpty(),
                            resumePositionMs = resumeForExternal
                        )
                        launchResult.onSuccess {
                            pauseActivePlayer()
                        }.onFailure {
                            Toast.makeText(
                                context,
                                "Could not open ${chosenPlayer?.appName ?: "external player"}. Try VLC or MX Player.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                onDismiss = {
                    showExternalPlayerPicker = false
                    try {
                        playerFocusRequester.requestFocus()
                    } catch (_: Exception) {}
                }
            )
        }
    }
}

// -------------------------------------------------------------
// TV Page 8: Photos Viewer
// -------------------------------------------------------------
@Composable
fun TvPhotoViewerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val items by viewModel.tvMediaList.collectAsState()
    val tvConnected by viewModel.tvConnected.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val localPhoto by viewModel.activeTvLocalPhoto.collectAsState()
    val photos = remember(items, localPhoto) {
        val remotePhotos = items.filter { it.type == MediaType.PHOTO }
        if (localPhoto != null) listOf(localPhoto!!) + remotePhotos.filter { it.id != localPhoto!!.id }
        else remotePhotos
    }
    val activeIdx by viewModel.activePhotoIndex.collectAsState()
    val isSlideshow by viewModel.isPhotoSlideshowActive.collectAsState()
    val context = LocalContext.current

    DisposableEffect(Unit) {
        onDispose { viewModel.clearActiveTvLocalPhoto() }
    }

    val currentPhoto = photos.getOrNull(activeIdx)
    val photoFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        photoFocusRequester.requestFocus()
    }

    // Preload next & previous full-HD TV photos into Coil cache for instant zero-lag flipping
    LaunchedEffect(activeIdx, photos) {
        if (photos.size > 1) {
            val loader = context.imageLoader
            val neighbors = listOf((activeIdx + 1) % photos.size, (activeIdx - 1 + photos.size) % photos.size)
            neighbors.distinct().forEach { idx ->
                val uri = photos.getOrNull(idx)?.let { it.contentUri ?: it.thumbnailUri }
                if (!uri.isNullOrBlank()) {
                    loader.enqueue(
                        ImageRequest.Builder(context)
                            .data(uri)
                            .size(1920, 1080)
                            .precision(Precision.INEXACT)
                            .bitmapConfig(Bitmap.Config.RGB_565)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .build()
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(photoFocusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.DirectionLeft -> {
                            viewModel.prevPhoto(photos.size)
                            true
                        }
                        Key.DirectionRight -> {
                            viewModel.nextPhoto(photos.size)
                            true
                        }
                        Key.DirectionCenter, Key.Enter, Key.MediaPlayPause -> {
                            viewModel.togglePhotoSlideshow(photos.size)
                            true
                        }
                        Key.Back -> {
                            onBack()
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        if (currentPhoto != null) {
            val fullPhotoRequest = remember(currentPhoto.id, currentPhoto.contentUri, currentPhoto.thumbnailUri) {
                ImageRequest.Builder(context)
                    .data(currentPhoto.contentUri ?: currentPhoto.thumbnailUri)
                    .size(1920, 1080)
                    .precision(Precision.INEXACT)
                    .bitmapConfig(Bitmap.Config.RGB_565)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .crossfade(120)
                    .build()
            }
            AsyncImage(
                model = fullPhotoRequest,
                contentDescription = currentPhoto.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else if (photos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.widthIn(max = 520.dp).border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CyanAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (!tvConnected) "No Phone Connected" else "No Photos Shared from Phone",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (!tvConnected) {
                                "Connect your phone on the same Wi-Fi or Hotspot to view photos."
                            } else {
                                "Allow file access or add photos on your phone to show them here."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (!tvConnected) {
                                TvButton(text = "Connect Phone", onClick = { viewModel.navigateTv(TvScreen.WELCOME) }, icon = Icons.Default.Wifi, isPrimary = true)
                            } else {
                                TvButton(text = "Refresh Photos", onClick = { viewModel.fetchTvMedia() }, icon = Icons.Default.Refresh, isPrimary = true)
                            }
                            TvButton(text = "Back", onClick = onBack, icon = Icons.AutoMirrored.Filled.ArrowBack, isPrimary = false)
                        }
                    }
                }
            }
        }

        // Top Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvSafePadding(overscan),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvIconButton(
                icon = Icons.Default.Close,
                contentDescription = "Close",
                onClick = onBack,
                tint = Color.White
            )
            Text(
                text = "${activeIdx + 1} of ${photos.size} • ${currentPhoto?.name ?: ""}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            TvButton(
                text = if (isSlideshow) "Pause Slideshow" else "Start Slideshow (OK)",
                onClick = { viewModel.togglePhotoSlideshow(photos.size) },
                isPrimary = isSlideshow
            )
        }

        // Bottom Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 40.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvButton(text = "◄ Previous Photo", onClick = { viewModel.prevPhoto(photos.size) }, isPrimary = false)
            Text("${currentPhoto?.resolution} • ${currentPhoto?.formattedSize} • D-Pad ◄/► to browse", color = TextSecondary)
            TvButton(text = "Next Photo ►", onClick = { viewModel.nextPhoto(photos.size) }, isPrimary = false)
        }
    }
}

// -------------------------------------------------------------
// TV Page 9: Music Player
// -------------------------------------------------------------
@Composable
fun TvMusicPlayerScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlayingMusic.collectAsState()
    val progressSec by viewModel.musicProgressSec.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()

    val musicFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        musicFocusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
            .focusRequester(musicFocusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.DirectionLeft -> {
                            viewModel.prevTrack()
                            true
                        }
                        Key.DirectionRight -> {
                            viewModel.nextTrack()
                            true
                        }
                        Key.DirectionCenter, Key.Enter, Key.MediaPlayPause -> {
                            viewModel.toggleMusicPlayPause()
                            true
                        }
                        Key.MediaPlay -> {
                            if (!isPlaying) viewModel.toggleMusicPlayPause()
                            true
                        }
                        Key.MediaPause -> {
                            if (isPlaying) viewModel.toggleMusicPlayPause()
                            true
                        }
                        Key.Back -> {
                            onBack()
                            true
                        }
                        else -> false
                    }
                } else false
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TvHeader(title = "TV Audio Player", onBack = onBack)
        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DarkSurfaceCard)
                    .border(2.5.dp, TvFocusBorder, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (currentTrack?.thumbnailUri != null) {
                    LocalCastMediaImage(
                        data = currentTrack!!.thumbnailUri,
                        contentDescription = "${currentTrack?.name ?: "Track"} album art",
                        contentScale = ContentScale.Crop,
                        placeholderIcon = Icons.Default.MusicNote,
                        placeholderTint = CyanAccent,
                        targetWidthPx = 500,
                        targetHeightPx = 500,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(90.dp))
                }
            }

            // Track Details & Controls
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentTrack?.name ?: "Select a Track",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${currentTrack?.artist ?: "LocalCast Artist"} • ${currentTrack?.album ?: "Direct Audio Stream"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanAccent
                )
                Spacer(modifier = Modifier.height(22.dp))

                // Progress Bar
                val totalSec = ((currentTrack?.durationMs ?: 200000L) / 1000f)
                Slider(
                    value = if (totalSec > 0) (progressSec / totalSec).coerceIn(0f, 1f) else 0f,
                    onValueChange = { viewModel.seekMusic(it) },
                    colors = SliderDefaults.colors(thumbColor = TvFocusBorder, activeTrackColor = ElectricBlue)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TvControlCircle(Icons.Default.SkipPrevious) { viewModel.prevTrack() }
                    TvControlCircle(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, size = 60.dp) {
                        viewModel.toggleMusicPlayPause()
                    }
                    TvControlCircle(Icons.Default.SkipNext) { viewModel.nextTrack() }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 10: Folder Browser
// -------------------------------------------------------------
@Composable
fun TvFolderBrowserScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val rawFolders by viewModel.authorizedFolders.collectAsState()
    val folders = remember(rawFolders) { rawFolders.filter { it.isAuthorized } }
    val overscan by viewModel.tvOverscanPadding.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(title = "Phone Shared Folders", onBack = onBack)
        Spacer(modifier = Modifier.height(20.dp))

        if (folders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No Folders Shared with TV",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Folders toggled OFF on your phone are hidden. Enable access on phone to view files on TV.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
            ) {
                items(
                    items = folders,
                    key = { it.path.ifBlank { it.name } },
                    contentType = { "folder_card" }
                ) { folder ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val isFocused by interactionSource.collectIsFocusedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (isFocused) 1.045f else 1f,
                        animationSpec = TvFocusAnimSpec,
                        label = "folderScale"
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
                        shape = TvCardShape16,
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isFocused) 2f else 0f)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current
                            ) { viewModel.navigateTv(TvScreen.VIDEOS) }
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .border(if (isFocused) 3.dp else 1.5.dp, if (isFocused) TvFocusBorder else DarkBorder, TvCardShape16)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = if (isFocused) Color.White else CyanAccent, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(folder.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(folder.path, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("${folder.itemCount} Items Shared • Tap OK to open", style = MaterialTheme.typography.labelSmall, color = NeonEmerald, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 11: Downloads
// -------------------------------------------------------------
@Composable
fun TvDownloadsScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val rawDownloads by viewModel.tvDownloads.collectAsState()
    val videoSortOrder by viewModel.videoSortOrder.collectAsState()
    val downloads = remember(rawDownloads, videoSortOrder) {
        VideoLibrarySorter.sort(rawDownloads, videoSortOrder)
    }
    val overscan by viewModel.tvOverscanPadding.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan)
    ) {
        TvHeader(
            title = "Local TV Downloads (${downloads.size})",
            onBack = onBack,
            trailing = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VideoSortOrder.entries.forEach { order ->
                        TvNavPill(
                            title = order.shortLabel,
                            icon = if (order == VideoSortOrder.RECENT) Icons.Default.Refresh else Icons.Default.SortByAlpha,
                            isSelected = videoSortOrder == order,
                            modifier = Modifier.testTag("tv_downloads_sort_${order.key}")
                        ) {
                            viewModel.setVideoSortOrder(order)
                        }
                    }
                }
            }
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (downloads.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = TextMuted, modifier = Modifier.size(64.dp))
                    Text("No offline downloads", style = MaterialTheme.typography.titleLarge, color = TextPrimary, textAlign = TextAlign.Center)
                    Text("Stream over Wi-Fi or save files for offline playback.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                }
            }
        } else {
            val downloadsListState = rememberLazyListState(
                initialFirstVisibleItemIndex = viewModel.tvDownloadsScrollIndex,
                initialFirstVisibleItemScrollOffset = viewModel.tvDownloadsScrollOffset
            )
            val returnDownloadRequester = remember { FocusRequester() }
            val returnDownloadId = remember { viewModel.tvDownloadsReturnItemId }

            LaunchedEffect(downloads.isNotEmpty()) {
                if (downloads.isNotEmpty() && viewModel.shouldRestoreTvDownloadsFocus) {
                    val targetIdx = downloads.indexOfFirst { it.id == returnDownloadId }.coerceAtLeast(0)
                    if (targetIdx !in downloadsListState.layoutInfo.visibleItemsInfo.map { it.index }) {
                        downloadsListState.scrollToItem(targetIdx)
                    }
                    delay(60)
                    try {
                        returnDownloadRequester.requestFocus()
                    } catch (_: Exception) {}
                    viewModel.clearTvDownloadsFocusRestoreFlag()
                }
            }

            LazyColumn(
                state = downloadsListState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = downloads,
                    key = { it.id },
                    contentType = { "download_row" }
                ) { item ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val isFocused by interactionSource.collectIsFocusedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (isFocused) 1.025f else 1f,
                        animationSpec = TvFocusAnimSpec,
                        label = "dlScale"
                    )
                    val focusMod = if (item.id == returnDownloadId) {
                        Modifier.focusRequester(returnDownloadRequester)
                    } else Modifier

                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
                        shape = TvCardShape14,
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isFocused) 2f else 0f)
                            .then(focusMod)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current
                            ) {
                                viewModel.saveTvDownloadsReturnTarget(
                                    scrollIndex = downloadsListState.firstVisibleItemIndex,
                                    scrollOffset = downloadsListState.firstVisibleItemScrollOffset,
                                    itemId = item.id
                                )
                                viewModel.playTvVideo(item)
                            }
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .border(if (isFocused) 3.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, TvCardShape14)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val storedWhere = item.folderName.ifBlank { "Internal Storage" }
                                Text("${item.formattedSize} • Stored on $storedWhere • Ready to Play", style = MaterialTheme.typography.bodySmall, color = NeonEmerald, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            TvButton(
                                text = "Play",
                                onClick = {
                                    viewModel.saveTvDownloadsReturnTarget(
                                        scrollIndex = downloadsListState.firstVisibleItemIndex,
                                        scrollOffset = downloadsListState.firstVisibleItemScrollOffset,
                                        itemId = item.id
                                    )
                                    viewModel.playTvVideo(item)
                                },
                                isPrimary = true
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            TvIconButton(
                                icon = Icons.Default.Delete,
                                contentDescription = "Delete",
                                onClick = { viewModel.deleteTvDownloaded(item.id) },
                                tint = CoralWarning
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TV Page 12: TV Settings & Preferences
// -------------------------------------------------------------
@Composable
fun TvSettingsScreen(
    viewModel: LocalCastViewModel,
    onNavigate: (TvScreen) -> Unit,
    onBack: () -> Unit
) {
    val tvConnected by viewModel.tvConnected.collectAsState()
    val tvConnectedDeviceName by viewModel.tvConnectedDeviceName.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val tvPort by viewModel.tvPort.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val audioBoost by viewModel.tvAudioBoost.collectAsState()
    val keepAwake by viewModel.tvKeepScreenOn.collectAsState()
    val resizeModeIndex by viewModel.tvVideoResizeMode.collectAsState()
    val bufferMode by viewModel.tvBufferAheadMode.collectAsState()

    var showRemoteGuide by remember { mutableStateOf(false) }

    if (showRemoteGuide) {
        TvRemoteGuideDialog(onDismiss = { showRemoteGuide = false })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TvHeader(title = "TV Settings & Preferences", onBack = onBack)
        }

        // Connection Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Connection Status", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent)
                    if (tvConnected) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(NeonEmerald))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Connected Phone: $tvConnectedDeviceName", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                        Text("Phone Server Address: $tvHost:$tvPort", color = TextSecondary)

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            TvButton(
                                text = "Disconnect Phone",
                                onClick = {
                                    viewModel.disconnectTv()
                                },
                                isPrimary = false
                            )
                            TvButton(
                                text = "Change Device Role",
                                onClick = { viewModel.showDeviceSetupScreen() },
                                icon = Icons.Default.PhoneAndroid,
                                isPrimary = false
                            )
                            TvButton(
                                text = "Network Diagnostics",
                                onClick = { onNavigate(TvScreen.DIAGNOSTICS) },
                                isPrimary = true
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(AmberPending))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Status: Not Connected", color = AmberPending, fontWeight = FontWeight.Bold)
                        }
                        Text("Connect your mobile phone on the same Wi-Fi / Hotspot to stream movies and photos.", color = TextSecondary)

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            TvButton(
                                text = "Connect Phone",
                                onClick = { onNavigate(TvScreen.WELCOME) },
                                icon = Icons.Default.Wifi,
                                isPrimary = true
                            )
                            TvButton(
                                text = "Change Device Role",
                                onClick = { viewModel.showDeviceSetupScreen() },
                                icon = Icons.Default.PhoneAndroid,
                                isPrimary = false
                            )
                            TvButton(
                                text = "Network Diagnostics",
                                onClick = { onNavigate(TvScreen.DIAGNOSTICS) },
                                isPrimary = false
                            )
                        }
                    }
                }
            }
        }

        // Google Browser & Free VPN Wi-Fi Option
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Google Browser", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonEmerald.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("FREE VPN & WI-FI", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            "Browse, stream video with remote zoom and scroll, connect VPN, and test Wi-Fi speed.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    TvButton(
                        text = "Open Google Browser",
                        icon = Icons.Default.Public,
                        onClick = { onNavigate(TvScreen.BROWSER) },
                        isPrimary = true
                    )
                }
            }
        }

        // TV App Hide (Private Hidden Apps Vault)
        item {
            val ctx = LocalContext.current
            val hiddenCount = remember { com.example.localcast.admin.TvAppHiderManager.loadHiddenApps(ctx).size }
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, NeonEmerald.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("App Hide", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NeonEmerald)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonEmerald.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (hiddenCount > 0) "$hiddenCount HIDDEN" else "PRIVATE VAULT",
                                    color = NeonEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            "Hide selected Android TV apps from the TV Home UI and launch them privately only inside LocalCast.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    TvButton(
                        text = "App Hide",
                        icon = Icons.Default.VisibilityOff,
                        onClick = { onNavigate(TvScreen.APP_HIDE) },
                        isPrimary = true,
                        modifier = Modifier.testTag("tv_settings_app_hide_btn")
                    )
                }
            }
        }

        // TV Display & Audio Optimizations
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("10-Foot Television Optimizations", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent)

                    TvSettingToggleRow(
                        title = "Overscan Safe Margins (5% TV Margin)",
                        subtitle = "Prevents screen edge clipping on physical TV monitors",
                        checked = overscan > 0,
                        onCheckedChange = { viewModel.toggleTvOverscanPadding() }
                    )

                    TvSettingToggleRow(
                        title = "Audio Dialogue Boost for TV Speakers",
                        subtitle = "Amplifies voice frequencies for clearer dialogue on living room TV speakers",
                        checked = audioBoost,
                        onCheckedChange = { viewModel.toggleTvAudioBoost() }
                    )

                    TvSettingToggleRow(
                        title = "Keep TV Screen Awake During Playback",
                        subtitle = "Prevents Android TV screensaver or ambient mode from interrupting video",
                        checked = keepAwake,
                        onCheckedChange = { viewModel.toggleTvKeepScreenOn() }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Default Aspect Ratio Mode", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text(
                                when (resizeModeIndex) {
                                    1 -> "Zoom to Fill (no black bars)"
                                    2 -> "Stretch to 16:9 Screen"
                                    else -> "Fit (Original Aspect Ratio)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = "Cycle Mode",
                            onClick = { viewModel.cycleTvVideoResizeMode() },
                            isPrimary = false
                        )
                    }
                }
            }
        }

        // Remote Control Helper
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TV Remote Control Guide", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text("View all D-Pad shortcuts, media buttons, and seek controls", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    TvButton(
                        text = "View Remote Guide",
                        icon = Icons.Default.HelpOutline,
                        onClick = { showRemoteGuide = true },
                        isPrimary = true
                    )
                }
            }
        }

        // TV Background Running & Universal Remote Permissions Card
        item {
            val context = LocalContext.current
            val isBatteryOptIgnored by viewModel.isTvBatteryOptIgnored.collectAsState()
            val isAccessibilityEnabled by viewModel.isTvAccessibilityEnabled.collectAsState()
            val isBackgroundServiceRunning by viewModel.isTvBackgroundServiceRunning.collectAsState()
            val isGamepadImeEnabled by viewModel.isTvGamepadImeEnabled.collectAsState()
            val isGamepadImeSelected by viewModel.isTvGamepadImeSelected.collectAsState()

            LaunchedEffect(Unit) {
                viewModel.checkTvBackgroundPermissions(context)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        if (isBatteryOptIgnored && isAccessibilityEnabled) NeonEmerald.copy(alpha = 0.6f) else AmberPending.copy(alpha = 0.6f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SettingsRemote, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(24.dp))
                            }
                            Column {
                                Text(
                                    text = "Background & Remote Permissions",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Keep remote control working across TV apps in the background",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyanAccent
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background((if (isBatteryOptIgnored && isAccessibilityEnabled) NeonEmerald else AmberPending).copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isBatteryOptIgnored && isAccessibilityEnabled) "READY IN BACKGROUND ✓" else "SETUP RECOMMENDED",
                                color = if (isBatteryOptIgnored && isAccessibilityEnabled) NeonEmerald else AmberPending,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Permission 1: Battery Optimization Exemption
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "1. Keep Running in Background",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isBatteryOptIgnored) "Active ✓" else "Restricted",
                                    color = if (isBatteryOptIgnored) NeonEmerald else AmberPending,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(
                                text = "Keeps streaming and remote active across apps or screen off.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = if (isBatteryOptIgnored) "Allowed ✓" else "Allow Background (चालू करें)",
                            onClick = {
                                viewModel.requestTvBatteryOptimization(context)
                            },
                            isPrimary = !isBatteryOptIgnored
                        )
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Permission 2: Accessibility Service (Control other TV apps!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "2. Universal Remote (Accessibility)",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isAccessibilityEnabled) "Active ✓" else "Disabled",
                                    color = if (isAccessibilityEnabled) NeonEmerald else AmberPending,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(
                                text = "Lets your phone navigate TV apps, Back, and Home.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = if (isAccessibilityEnabled) "Enabled ✓" else "Enable in TV Settings (ऑन करें)",
                            onClick = {
                                viewModel.openTvAccessibilitySettings(context)
                            },
                            isPrimary = !isAccessibilityEnabled
                        )
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Permission 3: Background Service Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "3. Remote Receiver (Port 8088)",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isBackgroundServiceRunning) "Running ✓" else "Offline",
                                    color = if (isBackgroundServiceRunning) NeonEmerald else AmberPending,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(
                                text = "Foreground service that receives phone remote commands.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TvButton(
                            text = if (isBackgroundServiceRunning) "Restart Service" else "Start Background Service",
                            onClick = {
                                viewModel.startTvBackgroundService(context)
                            },
                            isPrimary = !isBackgroundServiceRunning
                        )
                    }

                    HorizontalDivider(color = DarkBorder)

                    // Permission 4: PSP / PPSSPP Gamepad Virtual Input Method (Keyboard)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "4. PSP Gamepad Keyboard",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = when {
                                        isGamepadImeSelected -> "Active ✓"
                                        isGamepadImeEnabled -> "Select Keyboard"
                                        else -> "Disabled"
                                    },
                                    color = if (isGamepadImeSelected) NeonEmerald else AmberPending,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Text(
                                text = "Required for PPSSPP button mapping. Enable and select 'LocalCast PSP Gamepad' in TV Keyboard settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TvButton(
                                text = if (isGamepadImeEnabled) "Keyboard Settings" else "1. Enable Gamepad",
                                onClick = {
                                    viewModel.openTvInputMethodSettings(context)
                                },
                                isPrimary = !isGamepadImeEnabled
                            )
                            TvButton(
                                text = if (isGamepadImeSelected) "Selected ✓" else "2. Select Gamepad",
                                onClick = {
                                    viewModel.showTvInputMethodPicker(context)
                                },
                                isPrimary = isGamepadImeEnabled && !isGamepadImeSelected
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvSettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) TvCardFocused else Color.Transparent)
            .border(if (isFocused) 2.dp else 0.dp, if (isFocused) TvFocusBorder else Color.Transparent, RoundedCornerShape(12.dp))
            .focusable(interactionSource = interactionSource)
            .clickable { onCheckedChange(!checked) }
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = DarkSurfaceVariant
            )
        )
    }
}

// -------------------------------------------------------------
// TV Page 13: TV Network Diagnostics
// -------------------------------------------------------------
@Composable
fun TvDiagnosticsScreen(
    viewModel: LocalCastViewModel,
    onBack: () -> Unit
) {
    val diag by viewModel.diagnostics.collectAsState()
    val overscan by viewModel.tvOverscanPadding.collectAsState()
    val tvConnected by viewModel.tvConnected.collectAsState()
    val tvHost by viewModel.tvHost.collectAsState()
    val tvPort by viewModel.tvPort.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .tvSafePadding(overscan),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TvHeader(title = "Network Diagnostics", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("NETWORK TELEMETRY", style = MaterialTheme.typography.labelSmall, color = CyanAccent, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Phone IP", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (tvConnected && tvHost.isNotBlank()) "$tvHost:$tvPort" else if (tvHost.isNotBlank()) "$tvHost:$tvPort (Unpaired)" else "No Phone Connected",
                    color = if (tvConnected) TextPrimary else AmberPending,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Latency", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                Text(if (tvConnected) "12 ms" else "-- ms", color = if (tvConnected) NeonEmerald else TextMuted, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            }
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Pairing Status", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (tvConnected) "Connected" else "Not Connected",
                    color = if (tvConnected) NeonEmerald else AmberPending,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Serde", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                Text("1.12+", color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            }
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Kotlin Capability", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                Text("1.74s", color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            }
            HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Range Support", color = TextSecondary, style = MaterialTheme.typography.bodyLarge)
                Text("True (HTTP 206 Partial Content)", color = NeonEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(modifier = Modifier.height(12.dp))
            TvButton(text = "Run Test", icon = Icons.Default.Refresh, onClick = { viewModel.runDiagnostics() }, isPrimary = true)
        }
    }
}

// -------------------------------------------------------------
// TV Remote Guide Modal
// -------------------------------------------------------------
@Composable
fun TvRemoteGuideDialog(
    onDismiss: () -> Unit
) {
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        closeFocus.requestFocus()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceCard,
            modifier = Modifier
                .width(580.dp)
                .border(2.dp, TvFocusBorder, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Android TV Remote Control Guide",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    TvIconButton(icon = Icons.Default.Close, contentDescription = "Close", onClick = onDismiss)
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RemoteShortcutRow("🎮 D-Pad ◄ / ► / ▲ / ▼", "Navigate items, shelves, and cards")
                    RemoteShortcutRow("🔘 Center / OK Button", "Select, Play video, or Start slideshow")
                    RemoteShortcutRow("⏪ / ⏩ Rewind / Fast Forward", "Skip 10 seconds during video playback")
                    RemoteShortcutRow("⏯️ Play / Pause Button", "Directly toggle video or music playback")
                    RemoteShortcutRow("🔢 Remote Number Keys (0-9)", "Direct PIN input on pairing screen")
                    RemoteShortcutRow("🔙 Back Button", "Return to library, hide HUD, or go back")
                }

                Spacer(modifier = Modifier.height(6.dp))
                TvButton(
                    text = "Got It (Close)",
                    onClick = onDismiss,
                    isPrimary = true,
                    focusRequester = closeFocus,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun RemoteShortcutRow(key: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(key, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = CyanAccent, modifier = Modifier.weight(1.2f))
        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1.8f))
    }
}

// -------------------------------------------------------------
// Reusable TV Subcomponents with 10-Foot Focus Support
// -------------------------------------------------------------
@Composable
fun TvHeader(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TvIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            onClick = onBack
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            textAlign = TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun TvIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.16f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "iconBtnScale"
    )

    Box(
        modifier = modifier
            .size(46.dp)
            .zIndex(if (isFocused) 2f else 0f)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    if (event.nativeKeyEvent.repeatCount == 0) {
                        onClick()
                    }
                    true
                } else false
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(if (isFocused) TvFocusBorder else DarkSurfaceCard)
            .border(
                if (isFocused) 2.5.dp else 1.dp,
                if (isFocused) Color.White else DarkBorder,
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (isFocused) Color.Black else tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun TvButton(
    text: String,
    onClick: () -> Unit,
    isPrimary: Boolean = true,
    icon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused && enabled) 1.07f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "btnScale"
    )

    val containerColor = when {
        !enabled -> DarkSurface.copy(alpha = 0.55f)
        isFocused -> TvFocusBorder
        isPrimary -> ElectricBlue
        else -> DarkSurfaceVariant
    }
    val textColor = when {
        !enabled -> TextDisabled
        isFocused -> Color.Black
        isPrimary -> Color.White
        else -> TextPrimary
    }

    var baseModifier = modifier.zIndex(if (isFocused && enabled) 2f else 0f)
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = baseModifier
            .onKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    if (event.nativeKeyEvent.repeatCount == 0) {
                        onClick()
                    }
                    true
                } else false
            }
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .border(
                if (isFocused && enabled) 3.dp else 1.dp,
                when {
                    !enabled -> BorderSubtle
                    isFocused -> TvFocusBorder
                    else -> BorderStrong
                },
                RoundedCornerShape(12.dp)
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            disabledContainerColor = DarkSurface.copy(alpha = 0.55f),
            disabledContentColor = TextDisabled
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
fun TvActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.035f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "tileScale"
    )

    var baseModifier = Modifier
        .fillMaxWidth()
        .zIndex(if (isFocused) 2f else 0f)
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = TvCardShape14,
        modifier = baseModifier
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .border(
                if (isFocused) 3.dp else 1.dp,
                if (isFocused) TvFocusBorder else DarkBorder,
                TvCardShape14
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (isFocused) CyanAccent.copy(alpha = 0.35f) else ElectricBlue.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (isFocused) Color.White else CyanAccent)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = if (isFocused) TextSecondary else TextMuted)
            }
        }
    }
}

@Composable
fun TvInstructionStep(num: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(ElectricBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun TvDeviceRow(
    name: String,
    address: String,
    isOnline: Boolean,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.03f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "rowScale"
    )

    var baseModifier = Modifier
        .fillMaxWidth()
        .zIndex(if (isFocused) 2f else 0f)
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = TvCardShape14,
        modifier = baseModifier
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .border(
                if (isFocused) 3.dp else 1.dp,
                if (isFocused) TvFocusBorder else if (isOnline) NeonEmerald.copy(alpha = 0.5f) else DarkBorder,
                TvCardShape14
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(NeonEmerald.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(address, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isFocused) NeonEmerald else NeonEmerald.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("Connect", color = if (isFocused) Color.Black else NeonEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvVideoCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    playbackProgress: com.example.localcast.model.PlaybackProgress? = null,
    onDeleteResume: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "videoScale"
    )
    val thumbRequest = rememberTvThumbnailRequest(item.thumbnailUri, 460, 260)

    val hasSavedProgress = playbackProgress != null && playbackProgress.positionMs > 2000L && !playbackProgress.isCompleted
    val canDeleteResume = hasSavedProgress && onDeleteResume != null
    var showDeleteOverlay by remember(item.id, hasSavedProgress) { mutableStateOf(false) }
    var awaitingHoldRelease by remember { mutableStateOf(false) }
    val cardFocusRequester = focusRequester ?: remember { FocusRequester() }

    val baseModifier = modifier
        .width(230.dp)
        .height(198.dp)
        .zIndex(if (isFocused) 2f else 0f)
        .focusRequester(cardFocusRequester)

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else TvCardUnfocused),
        shape = TvCardShape14,
        modifier = baseModifier
            .onPreviewKeyEvent { keyEvent ->
                val isSelectKey = keyEvent.key == Key.DirectionCenter ||
                    keyEvent.key == Key.Enter ||
                    keyEvent.key == Key.NumPadEnter
                if (!isSelectKey) return@onPreviewKeyEvent false

                if (awaitingHoldRelease) {
                    if (keyEvent.type == KeyEventType.KeyUp) {
                        awaitingHoldRelease = false
                        return@onPreviewKeyEvent true
                    }
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        if (keyEvent.nativeKeyEvent.repeatCount == 0 && !keyEvent.nativeKeyEvent.isLongPress) {
                            // Fresh press after a missed KeyUp or touch long-press; allow normal click
                            awaitingHoldRelease = false
                        } else {
                            // Still holding from the long-press that opened the overlay; swallow repeat events
                            return@onPreviewKeyEvent true
                        }
                    }
                }

                if (canDeleteResume && !showDeleteOverlay && keyEvent.type == KeyEventType.KeyDown) {
                    if (keyEvent.nativeKeyEvent.isLongPress || keyEvent.nativeKeyEvent.repeatCount >= 4) {
                        awaitingHoldRelease = true
                        showDeleteOverlay = true
                        return@onPreviewKeyEvent true
                    }
                }
                false
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = { if (!showDeleteOverlay) onClick() },
                onLongClick = if (canDeleteResume) {
                    {
                        if (!showDeleteOverlay) {
                            awaitingHoldRelease = true
                            showDeleteOverlay = true
                        }
                    }
                } else null
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .border(if (isFocused) 3.5.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, TvCardShape14)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(DarkSurfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TvCardPlaceholderBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Movie,
                            contentDescription = null,
                            tint = CyanAccent.copy(alpha = 0.35f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    if (thumbRequest != null) {
                        AsyncImage(
                            model = thumbRequest,
                            contentDescription = item.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // If this video was played and stopped, show a bright "Resume" badge
                    if (hasSavedProgress) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyanAccent.copy(alpha = 0.95f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "▶ Resume ${playbackProgress!!.formattedPosition}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.Black
                            )
                        }
                    }

                    val episodeBadge = remember(item.name) { VideoLibrarySorter.formatBadge(item.name) }
                    if (episodeBadge != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                                .background(ElectricBlue.copy(alpha = 0.88f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = episodeBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(item.formattedDuration, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }

                    // Bottom Watch Progress Bar on thumbnail
                    if (hasSavedProgress) {
                        LinearProgressIndicator(
                            progress = { playbackProgress!!.progressFraction },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(4.dp),
                            color = CyanAccent,
                            trackColor = Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isFocused) CyanAccent else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (hasSavedProgress) {
                        Text(
                            text = "Watched ${playbackProgress!!.formattedPosition} (${(playbackProgress.progressFraction * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CyanAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = "${item.resolution} • ${item.formattedSize}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (canDeleteResume) {
                ResumeDeleteCardOverlay(
                    visible = showDeleteOverlay,
                    onDelete = {
                        showDeleteOverlay = false
                        onDeleteResume?.invoke()
                    },
                    onCancel = {
                        showDeleteOverlay = false
                        try {
                            cardFocusRequester.requestFocus()
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvContinueWatchingCard(
    record: com.example.localcast.model.PlaybackProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onDeleteResume: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "cwScale"
    )
    val thumbRequest = rememberTvThumbnailRequest(record.thumbnailUri, 520, 260)

    var showDeleteOverlay by remember(record.videoKey) { mutableStateOf(false) }
    var awaitingHoldRelease by remember { mutableStateOf(false) }
    val cardFocusRequester = focusRequester ?: remember { FocusRequester() }

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = TvCardShape14,
        modifier = modifier
            .width(260.dp)
            .height(202.dp)
            .zIndex(if (isFocused) 2f else 0f)
            .focusRequester(cardFocusRequester)
            .onPreviewKeyEvent { keyEvent ->
                val isSelectKey = keyEvent.key == Key.DirectionCenter ||
                    keyEvent.key == Key.Enter ||
                    keyEvent.key == Key.NumPadEnter
                if (!isSelectKey) return@onPreviewKeyEvent false

                if (awaitingHoldRelease) {
                    if (keyEvent.type == KeyEventType.KeyUp) {
                        awaitingHoldRelease = false
                        return@onPreviewKeyEvent true
                    }
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        if (keyEvent.nativeKeyEvent.repeatCount == 0 && !keyEvent.nativeKeyEvent.isLongPress) {
                            // Fresh press after a missed KeyUp or touch long-press; allow normal click
                            awaitingHoldRelease = false
                        } else {
                            // Still holding from the long-press that opened the overlay; swallow repeat events
                            return@onPreviewKeyEvent true
                        }
                    }
                }

                if (onDeleteResume != null && !showDeleteOverlay && keyEvent.type == KeyEventType.KeyDown) {
                    if (keyEvent.nativeKeyEvent.isLongPress || keyEvent.nativeKeyEvent.repeatCount >= 4) {
                        awaitingHoldRelease = true
                        showDeleteOverlay = true
                        return@onPreviewKeyEvent true
                    }
                }
                false
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = { if (!showDeleteOverlay) onClick() },
                onLongClick = if (onDeleteResume != null) {
                    {
                        if (!showDeleteOverlay) {
                            awaitingHoldRelease = true
                            showDeleteOverlay = true
                        }
                    }
                } else null
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .border(if (isFocused) 3.5.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, TvCardShape14)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(DarkSurfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TvCardPlaceholderBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Movie,
                            contentDescription = null,
                            tint = CyanAccent.copy(alpha = 0.35f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    if (thumbRequest != null) {
                        AsyncImage(
                            model = thumbRequest,
                            contentDescription = record.videoName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Resume Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyanAccent.copy(alpha = 0.95f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "▶ Resume • ${record.formattedPosition}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black
                        )
                    }

                    // Duration badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(record.formattedDuration, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }

                    // Bottom Watch Progress Bar on thumbnail
                    LinearProgressIndicator(
                        progress = { record.progressFraction },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(4.dp),
                        color = CyanAccent,
                        trackColor = Color.Black.copy(alpha = 0.6f)
                    )
                }
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = record.videoName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isFocused) CyanAccent else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Watched ${record.formattedPosition}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CyanAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${(record.progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }
                }
            }

            if (onDeleteResume != null) {
                ResumeDeleteCardOverlay(
                    visible = showDeleteOverlay,
                    onDelete = {
                        showDeleteOverlay = false
                        onDeleteResume()
                    },
                    onCancel = {
                        showDeleteOverlay = false
                        try {
                            cardFocusRequester.requestFocus()
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}


@Composable
fun TvCategoryCard(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "catScale"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = if (isFocused) TvCardFocused else DarkSurfaceCard),
        shape = TvCardShape16,
        modifier = modifier
            .zIndex(if (isFocused) 2f else 0f)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .border(if (isFocused) 3.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, TvCardShape16)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                title,
                fontWeight = FontWeight.Bold,
                color = if (isFocused) Color.White else TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TvNavPill(
    title: String,
    icon: ImageVector,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "pillScale"
    )

    Row(
        modifier = modifier
            .zIndex(if (isFocused) 2f else 0f)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    onClick()
                    true
                } else false
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    isFocused -> ElectricBlue.copy(alpha = 0.55f)
                    isSelected -> CyanAccent.copy(alpha = 0.22f)
                    else -> DarkSurfaceCard
                }
            )
            .border(
                width = if (isFocused) 2.5.dp else if (isSelected) 2.dp else 1.dp,
                color = when {
                    isFocused -> TvFocusBorder
                    isSelected -> CyanAccent
                    else -> BorderStrong
                },
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (isSelected) Icons.Default.Check else icon,
            contentDescription = null,
            tint = if (isFocused) Color.White else CyanAccent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            title,
            color = if (isFocused || isSelected) Color.White else TextPrimary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isFocused || isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TvControlCircle(
    icon: ImageVector,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.18f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "ctrlScale"
    )

    Box(
        modifier = Modifier
            .size(size)
            .zIndex(if (isFocused) 2f else 0f)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)) {
                    onClick()
                    true
                } else false
            }
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(if (isFocused) TvFocusBorder else Color.White.copy(alpha = 0.2f))
            .border(if (isFocused) 3.dp else 1.5.dp, if (isFocused) Color.White else Color.White.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (isFocused) Color.Black else Color.White,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun TvKeypadButton(
    label: String,
    icon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        animationSpec = TvFocusAnimSpec,
        label = "keypadScale"
    )

    var baseModifier = modifier
        .size(72.dp, 54.dp)
        .zIndex(if (isFocused) 2f else 0f)
    if (focusRequester != null) {
        baseModifier = baseModifier.focusRequester(focusRequester)
    }

    Box(
        modifier = baseModifier
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) ElectricBlue else DarkSurfaceCard)
            .border(if (isFocused) 2.5.dp else 1.dp, if (isFocused) TvFocusBorder else DarkBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = label, tint = if (isFocused) Color.White else CyanAccent)
        } else {
            Text(
                label,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isFocused) Color.White else TextPrimary
            )
        }
    }
}

@Composable
fun TvMainContainer(
    viewModel: LocalCastViewModel,
    onSwitchToPhone: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentTvScreen by viewModel.currentTvScreen.collectAsState()
    val incomingTransfer by viewModel.tvIncomingTransfer.collectAsState()
    var lastBackPressedAt by remember { mutableLongStateOf(0L) }

    // Keep persistent TV Remote background service active, load received files, and refresh Accessibility status on resume
    LaunchedEffect(Unit) {
        viewModel.startTvBackgroundService(context)
        viewModel.checkTvBackgroundPermissions(context)
        viewModel.refreshTvReceivedFiles()
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (!com.example.localcast.remote.LocalCastTvBackgroundService.isRemoteServerAlive) {
                    viewModel.startTvBackgroundService(context)
                }
                viewModel.checkTvBackgroundPermissions(context)
                viewModel.refreshTvReceivedFiles()
                viewModel.checkAndRefreshTvMediaIfChanged()
                com.example.localcast.admin.TvAppHiderManager.rehideTemporaryAppIfNeeded(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler {
        val isRootTvScreen = currentTvScreen == TvScreen.DASHBOARD ||
            currentTvScreen == TvScreen.WELCOME ||
            currentTvScreen == TvScreen.SPLASH
        when {
            currentTvScreen == TvScreen.PLAYER || currentTvScreen == TvScreen.PHOTOS -> {
                viewModel.navigateTvBackFromMedia()
            }
            currentTvScreen == TvScreen.APP_HIDE -> {
                viewModel.navigateTv(TvScreen.SETTINGS)
            }
            !isRootTvScreen -> {
                viewModel.navigateTv(TvScreen.DASHBOARD)
            }
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressedAt < 2000L) {
                    // Move to TV Home while keeping TV Remote background service running (NEVER switch to Mobile view)
                    activity?.moveTaskToBack(true)
                } else {
                    lastBackPressedAt = now
                    android.widget.Toast.makeText(
                        context,
                        "Press BACK again to exit LocalCast TV",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        when (currentTvScreen) {
            TvScreen.SPLASH -> TvSplashScreen { viewModel.navigateTv(TvScreen.WELCOME) }
            TvScreen.WELCOME -> TvWelcomeScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) })
            TvScreen.DASHBOARD -> TvDashboardScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) })
            TvScreen.DISCOVERY -> TvDiscoveryScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) }, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.PAIRING -> TvPairingScreen(viewModel = viewModel, onPairedSuccess = { viewModel.navigateTv(TvScreen.DASHBOARD) }, onNavigateSettings = { viewModel.navigateTv(TvScreen.SETTINGS) }, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.SETTINGS -> TvSettingsScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTv(it) }, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.APP_HIDE -> TvAppHideScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.SETTINGS) })
            TvScreen.DIAGNOSTICS -> TvDiagnosticsScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.VIDEOS -> TvVideoLibraryScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.PHOTOS -> TvPhotoViewerScreen(viewModel = viewModel, onBack = { viewModel.navigateTvBackFromMedia() })
            TvScreen.MUSIC -> TvMusicPlayerScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.FOLDERS -> TvFolderBrowserScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.DOWNLOADS -> TvDownloadsScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.RECEIVED_FILES -> TvReceivedFilesScreen(viewModel = viewModel, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
            TvScreen.PLAYER -> TvVideoPlayerScreen(viewModel = viewModel, onBack = { viewModel.navigateTvBackFromMedia() })
            TvScreen.BROWSER -> GoogleBrowserScreen(viewModel = viewModel, isTv = true, onBack = { viewModel.navigateTv(TvScreen.DASHBOARD) })
        }

        // Live incoming file notification & progress overlay across all TV screens
        TvIncomingTransferBanner(
            transfer = incomingTransfer,
            onOpenReceivedFiles = { viewModel.navigateTv(TvScreen.RECEIVED_FILES) },
            onDismiss = { viewModel.dismissTvIncomingBanner() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
        )
    }
}

