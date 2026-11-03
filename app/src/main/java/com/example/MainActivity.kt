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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.localcast.ui.mobile.HomeScreen
import com.example.localcast.ui.mobile.MobileTvRemoteScreen
import com.example.localcast.ui.mobile.VideoPlayerScreen
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.MobileScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PureBlack

import com.example.localcast.model.AppMode
import com.example.localcast.ui.tv.TvMainContainer

class MainActivity : ComponentActivity() {

    private val viewModel: LocalCastViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val appMode by viewModel.appMode.collectAsState()
                val currentScreen by viewModel.currentScreen.collectAsState()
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
                    BackHandler(enabled = currentScreen != MobileScreen.HOME) {
                        viewModel.navigateTo(MobileScreen.HOME)
                    }

                    Scaffold(
                        contentWindowInsets = if (currentScreen == MobileScreen.TV_REMOTE) {
                            WindowInsets(0, 0, 0, 0)
                        } else {
                            WindowInsets.safeDrawing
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
                                        androidx.compose.foundation.layout.PaddingValues(0.dp)
                                    } else {
                                        innerPadding
                                    }
                                )
                                .background(if (currentScreen == MobileScreen.TV_REMOTE) PureBlack else DarkBackground)
                        ) {
                            when (currentScreen) {
                                MobileScreen.HOME -> {
                                    HomeScreen(
                                        viewModel = viewModel,
                                        onNavigateToRemote = { viewModel.navigateTo(MobileScreen.TV_REMOTE) },
                                        onNavigateToPlayer = { viewModel.navigateTo(MobileScreen.VIDEO_PLAYER) }
                                    )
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
                            }
                        }
                    }
                }
            }
        }
    }
}
