package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localcast.model.AppMode
import com.example.localcast.ui.browser.GoogleBrowserScreen
import com.example.localcast.ui.components.LocalCastHeader
import com.example.localcast.ui.mobile.HomeScreen
import com.example.localcast.ui.mobile.MobileTvRemoteScreen
import com.example.localcast.ui.mobile.PhoneConnectScreen
import com.example.localcast.ui.mobile.PhoneMediaScreen
import com.example.localcast.ui.mobile.PhoneSettingsScreen
import com.example.localcast.ui.mobile.VideoPlayerScreen
import com.example.localcast.ui.tv.TvMainContainer
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.MobileScreen
import com.example.localcast.viewmodel.PhoneTab
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.TextMuted

class MainActivity : ComponentActivity() {

    private val viewModel: LocalCastViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val appMode by viewModel.appMode.collectAsState()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val phoneTab by viewModel.phoneTab.collectAsState()
                val serverInfo by viewModel.serverInfo.collectAsState()
                val context = LocalContext.current

                LaunchedEffect(Unit) {
                    viewModel.toastEvent.collect { message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                }

                if (appMode == AppMode.TV_RECEIVER) {
                    TvMainContainer(
                        viewModel = viewModel,
                        onSwitchToPhone = { viewModel.setAppMode(AppMode.PHONE_SENDER) }
                    )
                } else {
                    BackHandler(enabled = currentScreen != MobileScreen.HOME || phoneTab != PhoneTab.HOME) {
                        if (currentScreen != MobileScreen.HOME) {
                            viewModel.navigateTo(MobileScreen.HOME)
                        } else if (phoneTab != PhoneTab.HOME) {
                            viewModel.selectPhoneTab(PhoneTab.HOME)
                        }
                    }

                    val isFullScreenOverlay = currentScreen == MobileScreen.TV_REMOTE ||
                        currentScreen == MobileScreen.VIDEO_PLAYER ||
                        currentScreen == MobileScreen.BROWSER

                    Scaffold(
                        topBar = {
                            if (!isFullScreenOverlay) {
                                LocalCastHeader(
                                    currentMode = appMode,
                                    onModeChanged = { viewModel.setAppMode(it) },
                                    serverStatus = serverInfo.status,
                                    ipAddress = serverInfo.ipAddress,
                                    port = serverInfo.port
                                )
                            }
                        },
                        bottomBar = {
                            if (!isFullScreenOverlay) {
                                LocalCastBottomBar(
                                    selectedTab = phoneTab,
                                    onSelectTab = { viewModel.selectPhoneTab(it) }
                                )
                            }
                        },
                        contentWindowInsets = when {
                            currentScreen == MobileScreen.TV_REMOTE -> WindowInsets(0, 0, 0, 0)
                            !isFullScreenOverlay -> WindowInsets(0, 0, 0, 0)
                            else -> WindowInsets.safeDrawing
                        },
                        containerColor = if (currentScreen == MobileScreen.TV_REMOTE) PureBlack else DarkBackground,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (currentScreen == MobileScreen.TV_REMOTE) PureBlack else DarkBackground)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    if (currentScreen == MobileScreen.TV_REMOTE) {
                                        PaddingValues(0.dp)
                                    } else {
                                        innerPadding
                                    }
                                )
                                .background(if (currentScreen == MobileScreen.TV_REMOTE) PureBlack else DarkBackground)
                        ) {
                            when (currentScreen) {
                                MobileScreen.HOME -> {
                                    when (phoneTab) {
                                        PhoneTab.HOME -> HomeScreen(
                                            viewModel = viewModel,
                                            onNavigateToRemote = { viewModel.navigateTo(MobileScreen.TV_REMOTE) },
                                            onNavigateToPlayer = { viewModel.navigateTo(MobileScreen.VIDEO_PLAYER) },
                                            onNavigateToBrowser = { viewModel.navigateTo(MobileScreen.BROWSER) }
                                        )
                                        PhoneTab.MEDIA -> PhoneMediaScreen(
                                            viewModel = viewModel,
                                            onNavigateToPlayer = { viewModel.navigateTo(MobileScreen.VIDEO_PLAYER) },
                                            onOpenFolderPrivacy = {
                                                viewModel.selectPhoneTab(PhoneTab.SETTINGS)
                                            }
                                        )
                                        PhoneTab.CONNECT -> PhoneConnectScreen(
                                            viewModel = viewModel,
                                            onNavigateToRemote = { viewModel.navigateTo(MobileScreen.TV_REMOTE) }
                                        )
                                        PhoneTab.SETTINGS -> PhoneSettingsScreen(
                                            viewModel = viewModel,
                                            onNavigateToRemote = { viewModel.navigateTo(MobileScreen.TV_REMOTE) },
                                            onNavigateToBrowser = { viewModel.navigateTo(MobileScreen.BROWSER) }
                                        )
                                    }
                                }
                                MobileScreen.TV_REMOTE -> {
                                    MobileTvRemoteScreen(
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateTo(MobileScreen.HOME) }
                                    )
                                }
                                MobileScreen.VIDEO_PLAYER -> {
                                    VideoPlayerScreen(
                                        viewModel = viewModel,
                                        onBack = { viewModel.navigateTo(MobileScreen.HOME) }
                                    )
                                }
                                MobileScreen.BROWSER -> {
                                    GoogleBrowserScreen(
                                        viewModel = viewModel,
                                        isTv = false,
                                        onBack = { viewModel.navigateTo(MobileScreen.HOME) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalCastBottomBar(
    selectedTab: PhoneTab,
    onSelectTab: (PhoneTab) -> Unit
) {
    Column(modifier = Modifier.background(DarkSurface)) {
        HorizontalDivider(color = DarkBorderSubtle, thickness = 1.dp)
        NavigationBar(
            containerColor = DarkSurface,
            windowInsets = WindowInsets.navigationBars,
            tonalElevation = 0.dp
        ) {
            val items = listOf(
                Triple(PhoneTab.HOME, "Home", Icons.Default.Home),
                Triple(PhoneTab.MEDIA, "Media", Icons.Default.Folder),
                Triple(PhoneTab.CONNECT, "Connect", Icons.Default.Cast),
                Triple(PhoneTab.SETTINGS, "Settings", Icons.Default.Settings)
            )
            items.forEach { (tab, label, icon) ->
                val selected = selectedTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CyanAccent,
                        indicatorColor = ElectricBlue,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_tab_${label.lowercase()}")
                )
            }
        }
    }
}
