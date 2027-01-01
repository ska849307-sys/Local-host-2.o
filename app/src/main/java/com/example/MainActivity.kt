package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localcast.model.AppMode
import com.example.localcast.transfer.QueuedSendFile
import com.example.localcast.transfer.SharedFileCategory
import com.example.localcast.ui.browser.GoogleBrowserScreen
import com.example.localcast.ui.common.DeviceSetupScreen
import com.example.localcast.ui.components.LocalCastHeader
import com.example.localcast.ui.mobile.MobileConnectTvScreen
import com.example.localcast.ui.mobile.MobileConnectionsScreen
import com.example.localcast.ui.mobile.MobileDashboardScreen
import com.example.localcast.ui.mobile.MobileDiagnosticsScreen
import com.example.localcast.ui.mobile.MobileFileAccessScreen
import com.example.localcast.ui.mobile.MobileFilesScreen
import com.example.localcast.ui.mobile.MobileMusicScreen
import com.example.localcast.ui.mobile.MobileOnboardingScreen
import com.example.localcast.ui.mobile.MobilePhotosScreen
import com.example.localcast.ui.mobile.MobileSettingsScreen
import com.example.localcast.ui.mobile.MobileShareFileScreen
import com.example.localcast.ui.mobile.MobileSplashScreen
import com.example.localcast.ui.mobile.MobileTransferScreen
import com.example.localcast.ui.mobile.MobileTvRemoteScreen
import com.example.localcast.ui.mobile.MobileVideosScreen
import com.example.localcast.ui.tv.TvMainContainer
import com.example.localcast.update.ForceUpdateBlockingScreen
import com.example.localcast.update.ForceUpdateDialog
import com.example.localcast.update.ForceUpdateViewModel
import com.example.localcast.update.UpdateUiState
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.MobileScreen
import com.example.ui.theme.AppElevation
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureOptimizedImageLoader()

        val pm = packageManager
        val isTvHardware = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
            pm.hasSystemFeature("android.hardware.type.television")

        val sharedVm = ViewModelProvider(this)[LocalCastViewModel::class.java]
        handleIncomingShareIntent(intent, sharedVm)

        setContent {
            val vm: LocalCastViewModel = viewModel()
            val forceUpdateVm: ForceUpdateViewModel = viewModel()
            val serverInfo by vm.serverInfo.collectAsState()
            val tvKeepOn by vm.tvKeepScreenOn.collectAsState()
            val appMode by vm.appMode.collectAsState()
            val updateState by forceUpdateVm.uiState.collectAsStateWithLifecycle()
            val isCheckingUpdate by forceUpdateVm.isChecking.collectAsStateWithLifecycle()
            val updateUrlError by forceUpdateVm.urlErrorMessage.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, forceUpdateVm) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> {
                            Log.i("LocalCastForceUpdate", "MainActivity ON_START -> verifying Force Update check is active")
                            forceUpdateVm.ensureStarted()
                        }
                        Lifecycle.Event.ON_RESUME -> {
                            Log.i("LocalCastForceUpdate", "MainActivity ON_RESUME -> rechecking Force Update state")
                            forceUpdateVm.recheckOnResume()
                        }
                        else -> {}
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(serverInfo.isScreenAwakeEnabled, tvKeepOn, appMode) {
                val keepOn = if (appMode == AppMode.TV_RECEIVER) tvKeepOn else serverInfo.isScreenAwakeEnabled
                if (keepOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(updateState) {
                Log.i(
                    "LocalCastForceUpdate",
                    "MainActivity Compose updateState observed -> ${updateState.javaClass.simpleName} | " +
                        "dialogVisible=${updateState !is UpdateUiState.UpToDate}"
                )
            }

            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                when (val currentUpdateState = updateState) {
                    is UpdateUiState.ForceUpdate -> {
                        ForceUpdateBlockingScreen(
                            state = currentUpdateState,
                            isChecking = isCheckingUpdate,
                            urlErrorMessage = updateUrlError,
                            onUpdateNow = { url -> forceUpdateVm.openUpdateUrl(context, url) },
                            onRecheck = { forceUpdateVm.manualRecheck() }
                        )
                    }
                    is UpdateUiState.OptionalUpdate -> {
                        LocalCastApp(viewModel = vm, isTvHardware = isTvHardware)
                        ForceUpdateDialog(
                            isForceUpdate = false,
                            config = currentUpdateState.config,
                            installedVersion = currentUpdateState.installedVersion,
                            isOfflineEnforcement = false,
                            isChecking = isCheckingUpdate,
                            urlErrorMessage = updateUrlError,
                            onUpdateNow = {
                                forceUpdateVm.openUpdateUrl(context, currentUpdateState.config.updateUrl)
                            },
                            onLater = { forceUpdateVm.dismissOptionalUpdate() }
                        )
                    }
                    UpdateUiState.UpToDate -> {
                        LocalCastApp(viewModel = vm, isTvHardware = isTvHardware)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val sharedVm = ViewModelProvider(this)[LocalCastViewModel::class.java]
        handleIncomingShareIntent(intent, sharedVm)
    }

    private fun handleIncomingShareIntent(intent: Intent?, vm: LocalCastViewModel) {
        if (intent == null) return
        if ((intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return

        val action = intent.action
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return

        val uris = linkedSetOf<Uri>()
        if (action == Intent.ACTION_SEND) {
            IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.let { uris.add(it) }
        } else {
            IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)?.forEach {
                if (it != null) uris.add(it)
            }
        }
        // Fallback to ClipData (used by many Android launchers & file managers when sharing APKs/files)
        val clip = intent.clipData
        if (clip != null) {
            for (i in 0 until clip.itemCount) {
                clip.getItemAt(i)?.uri?.let { uris.add(it) }
            }
        }

        if (uris.isEmpty()) return

        val fallbackMime = intent.type?.takeIf { it.isNotBlank() && it != "*/*" } ?: "application/octet-stream"
        val extraTitle = intent.getStringExtra(Intent.EXTRA_SUBJECT)
            ?: intent.getStringExtra(Intent.EXTRA_TITLE)

        val queuedFiles = uris.mapIndexed { index, uri ->
            extractSharedUriMetadata(uri, fallbackMime, if (uris.size == 1) extraTitle else null, index)
        }

        // Prevent re-processing the same share intent on configuration change
        intent.action = Intent.ACTION_MAIN
        intent.removeExtra(Intent.EXTRA_STREAM)
        intent.clipData = null

        vm.handleIncomingExternalShare(queuedFiles)
    }

    private fun extractSharedUriMetadata(
        uri: Uri,
        fallbackMime: String,
        titleHint: String?,
        index: Int
    ): QueuedSendFile {
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: Exception) {}

        var name = ""
        var sizeBytes = 0L
        try {
            contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nIdx >= 0) cursor.getString(nIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                    if (sIdx >= 0 && !cursor.isNull(sIdx)) sizeBytes = cursor.getLong(sIdx)
                }
            }
        } catch (_: Exception) {}

        if (sizeBytes <= 0L) {
            try {
                contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    if (afd.length > 0L) sizeBytes = afd.length
                }
            } catch (_: Exception) {}
        }

        val resolvedMime = contentResolver.getType(uri)?.takeIf { it.isNotBlank() && it != "*/*" } ?: fallbackMime
        if (name.isBlank()) {
            name = titleHint?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "SharedFile_${index + 1}"
        }
        if (resolvedMime == "application/vnd.android.package-archive" && !name.endsWith(".apk", ignoreCase = true)) {
            name = "$name.apk"
        }

        return QueuedSendFile(
            uri = uri,
            name = name,
            sizeBytes = sizeBytes,
            mimeType = resolvedMime,
            category = SharedFileCategory.detect(name, resolvedMime)
        )
    }

    private fun configureOptimizedImageLoader() {
        val appCtx = applicationContext
        val loader = ImageLoader.Builder(appCtx)
            .memoryCache {
                MemoryCache.Builder(appCtx)
                    .maxSizePercent(0.25)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(appCtx.cacheDir, "localcast_img_cache"))
                    .maxSizeBytes(80L * 1024L * 1024L)
                    .build()
            }
            .allowHardware(true)
            .allowRgb565(true)
            .respectCacheHeaders(false)
            .crossfade(false)
            .build()
        Coil.setImageLoader(loader)
    }
}

@Composable
fun LocalCastApp(
    viewModel: LocalCastViewModel,
    isTvHardware: Boolean
) {
    val appMode by viewModel.appMode.collectAsState()
    val showSetup by viewModel.isDeviceSetupScreenVisible.collectAsState()

    if (showSetup) {
        BackHandler(enabled = viewModel.isRoleAlreadySaved()) {
            viewModel.dismissDeviceSetupScreen()
        }
        DeviceSetupScreen(
            isTvHardware = isTvHardware,
            onSelectPhone = { viewModel.selectDeviceType(AppMode.PHONE_SENDER) },
            onSelectTv = { viewModel.selectDeviceType(AppMode.TV_RECEIVER) }
        )
        return
    }

    // Fast-path TV Receiver UI without subscribing to phone-only StateFlows (zero extra recompositions on TV!)
    if (appMode == AppMode.TV_RECEIVER) {
        TvMainContainer(
            viewModel = viewModel,
            onSwitchToPhone = { viewModel.setAppMode(AppMode.PHONE_SENDER) }
        )
        return
    }

    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val mobileScreen by viewModel.mobileScreen.collectAsState()
    val serverInfo by viewModel.serverInfo.collectAsState()
    val incomingPairRequest by viewModel.incomingPairRequest.collectAsState()
    val pairNotice by viewModel.pairNotificationMessage.collectAsState()

    val requiredPermissions = remember {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_AUDIO
            )
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    var hasStoragePermission by remember {
        mutableStateOf(
            requiredPermissions.any {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    var showPermissionDialog by remember { mutableStateOf(!hasStoragePermission) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.any { it }
        hasStoragePermission = granted
        showPermissionDialog = false
        if (granted) {
            viewModel.refreshMediaFiles()
        }
    }

    LaunchedEffect(pairNotice) {
        pairNotice?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearPairNotification()
        }
    }

    // Double back to exit on root mobile dashboard
    var lastBackPressedAt by remember { mutableLongStateOf(0L) }
    BackHandler(enabled = !showSetup && appMode == AppMode.PHONE_SENDER) {
        if (mobileScreen == MobileScreen.TRANSFER) {
            viewModel.navigateMobile(MobileScreen.SETTINGS)
        } else if (mobileScreen != MobileScreen.DASHBOARD) {
            viewModel.navigateMobile(MobileScreen.DASHBOARD)
        } else {
            val now = System.currentTimeMillis()
            if (now - lastBackPressedAt < 2000L) {
                activity?.finish()
            } else {
                lastBackPressedAt = now
                Toast.makeText(context, "Press BACK again to exit app", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Incoming Pair Request Approval Dialog
    incomingPairRequest?.let { req ->
        AlertDialog(
            onDismissRequest = { viewModel.declinePairRequest(req) },
            containerColor = DarkSurfaceCard,
            icon = { Icon(Icons.Default.Tv, contentDescription = null, tint = CyanAccent) },
            title = { Text("TV Connection Request", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${req.clientName} wants to connect and view your shared LocalCast folders.", color = TextSecondary)
                    Text("IP: ${req.clientIp}", color = CyanAccent, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.acceptPairRequest(req) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Allow & Connect", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { viewModel.declinePairRequest(req) }) {
                    Text("Decline", color = TextSecondary)
                }
            }
        )
    }

    // Storage Permission Dialog (shown gently when permission not granted)
    if (showPermissionDialog && !showSetup && !hasStoragePermission && appMode == AppMode.PHONE_SENDER) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            containerColor = DarkSurfaceCard,
            icon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CyanAccent) },
            title = { Text("Allow File Permission", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Allow LocalCast to scan your videos, photos, and music so you can play them smoothly or cast privately to your Android TV.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { permissionLauncher.launch(requiredPermissions) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Allow Access", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Later", color = TextSecondary)
                }
            }
        )
    }

    val showChrome = mobileScreen !in setOf(
        MobileScreen.SPLASH,
        MobileScreen.ONBOARDING,
        MobileScreen.BROWSER,
        MobileScreen.TV_REMOTE
    )

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            if (showChrome) {
                LocalCastHeader(
                    currentMode = appMode,
                    onModeChanged = { newMode -> viewModel.setAppMode(newMode) },
                    serverStatus = serverInfo.status,
                    ipAddress = serverInfo.ipAddress,
                    port = serverInfo.port
                )
            }
        },
        bottomBar = {
            if (showChrome) {
                NavigationBar(
                    containerColor = DarkSurface,
                    tonalElevation = AppElevation.high,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    val isHome = mobileScreen == MobileScreen.DASHBOARD
                    val isMedia = mobileScreen in setOf(
                        MobileScreen.VIDEOS,
                        MobileScreen.PHOTOS,
                        MobileScreen.MUSIC,
                        MobileScreen.ALL_FILES,
                        MobileScreen.FILE_ACCESS
                    )
                    val isConnect = mobileScreen in setOf(
                        MobileScreen.CONNECT_TV,
                        MobileScreen.CONNECTIONS,
                        MobileScreen.SHARE_FILE,
                        MobileScreen.DIAGNOSTICS
                    )
                    val isSettings = mobileScreen in setOf(
                        MobileScreen.SETTINGS,
                        MobileScreen.TRANSFER
                    )

                    NavigationBarItem(
                        selected = isHome,
                        onClick = { viewModel.navigateMobile(MobileScreen.DASHBOARD) },
                        icon = {
                            Icon(
                                imageVector = if (isHome) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = { Text("Home", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = CyanAccent,
                            indicatorColor = ElectricBlue,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                    NavigationBarItem(
                        selected = isMedia,
                        onClick = { viewModel.navigateMobile(MobileScreen.VIDEOS) },
                        icon = {
                            Icon(
                                imageVector = if (isMedia) Icons.Filled.Folder else Icons.Outlined.Folder,
                                contentDescription = "Media"
                            )
                        },
                        label = { Text("Media", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = CyanAccent,
                            indicatorColor = ElectricBlue,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                    NavigationBarItem(
                        selected = isConnect,
                        onClick = { viewModel.navigateMobile(MobileScreen.CONNECT_TV) },
                        icon = {
                            Icon(
                                imageVector = if (isConnect) Icons.Filled.CastConnected else Icons.Outlined.Cast,
                                contentDescription = "Connect"
                            )
                        },
                        label = { Text("Connect", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = CyanAccent,
                            indicatorColor = ElectricBlue,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                    NavigationBarItem(
                        selected = isSettings,
                        onClick = { viewModel.navigateMobile(MobileScreen.SETTINGS) },
                        icon = {
                            Icon(
                                imageVector = if (isSettings) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        label = { Text("Settings", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = CyanAccent,
                            indicatorColor = ElectricBlue,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            when (mobileScreen) {
                MobileScreen.SPLASH -> MobileSplashScreen(
                    onContinue = { viewModel.navigateMobile(MobileScreen.ONBOARDING) },
                    onSkipToDashboard = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.ONBOARDING -> MobileOnboardingScreen(
                    onFinished = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.DASHBOARD -> MobileDashboardScreen(
                    viewModel = viewModel,
                    onNavigate = { viewModel.navigateMobile(it) }
                )
                MobileScreen.CONNECT_TV -> MobileConnectTvScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.FILE_ACCESS -> MobileFileAccessScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.VIDEOS -> MobileVideosScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.PHOTOS -> MobilePhotosScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.MUSIC -> MobileMusicScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.ALL_FILES -> MobileFilesScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.CONNECTIONS -> MobileConnectionsScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.TRANSFER -> MobileTransferScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.SETTINGS) }
                )
                MobileScreen.SETTINGS -> MobileSettingsScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.DIAGNOSTICS -> MobileDiagnosticsScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.BROWSER -> GoogleBrowserScreen(
                    viewModel = viewModel,
                    isTv = false,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.TV_REMOTE -> MobileTvRemoteScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
                MobileScreen.SHARE_FILE -> MobileShareFileScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateMobile(MobileScreen.DASHBOARD) }
                )
            }
        }
    }
}
