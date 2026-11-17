package com.example.localcast.ui.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.localcast.model.MediaType
import com.example.localcast.model.ServerStatus
import com.example.localcast.viewmodel.LocalCastViewModel
import com.example.localcast.viewmodel.PhoneTab
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.ElectricYellow
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.PureBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: LocalCastViewModel,
    onNavigateToRemote: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    onNavigateToBrowser: () -> Unit
) {
    val serverInfo by viewModel.serverInfo.collectAsState()
    val mediaItems by viewModel.mediaItems.collectAsState()
    val authorizedFolders by viewModel.authorizedFolders.collectAsState()
    val showPrivacySheet by viewModel.showFolderPrivacySheet.collectAsState()

    val isSharing = serverInfo.status == ServerStatus.SHARING
    val connectedClients = serverInfo.connectedClients

    val videoCount = mediaItems.count { it.type == MediaType.VIDEO }
    val photoCount = mediaItems.count { it.type == MediaType.PHOTO }
    val musicCount = mediaItems.count { it.type == MediaType.AUDIO }
    val allFilesCount = mediaItems.size

    val allowedFoldersCount = authorizedFolders.count { it.isAuthorized }
    val totalFoldersCount = authorizedFolders.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Sharing Server Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        color = if (isSharing) NeonEmerald.copy(alpha = 0.85f) else DarkBorder,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .testTag("card_sharing_server")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SHARING SERVER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isSharing) "Sharing Active" else "Server Offline",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = if (isSharing) NeonEmerald else TextMuted
                            )
                        }

                        Button(
                            onClick = { viewModel.toggleSharingServer() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSharing) Color(0xFFFF4757) else NeonEmerald,
                                contentColor = if (isSharing) Color.White else PureBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("button_toggle_sharing")
                        ) {
                            Text(
                                text = if (isSharing) "Stop Sharing" else "Start Sharing",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    HorizontalDivider(
                        color = DarkBorder,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Network Address",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${serverInfo.ipAddress}:${serverInfo.port}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Pairing PIN",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = serverInfo.pinCode,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = CyanAccent
                            )
                        }
                    }
                }
            }
        }

        // 2. TV Connection Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (connectedClients.isNotEmpty()) NeonEmerald.copy(alpha = 0.6f) else DarkBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { viewModel.selectPhoneTab(PhoneTab.CONNECT) }
                    .testTag("card_tv_connection")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (connectedClients.isNotEmpty()) NeonEmerald.copy(alpha = 0.16f)
                                    else ElectricBlue.copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = "TV Connection",
                                tint = if (connectedClients.isNotEmpty()) NeonEmerald else ElectricBlueLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (connectedClients.isEmpty()) "No TV Connected"
                                else "${connectedClients.size} TV Connected",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = if (connectedClients.isEmpty()) "Tap to view QR & Pairing PIN"
                                else connectedClients.joinToString(", ") { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (connectedClients.isEmpty()) TextSecondary else NeonEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Connect",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 3. Media & Management Header
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Media & Management",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                color = TextPrimary
            )
        }

        // 4. 2-Column Management Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ManagementGridCard(
                        title = "Videos",
                        subtitle = "$videoCount items",
                        icon = Icons.Default.Movie,
                        accentColor = ElectricBlueLight,
                        onClick = { viewModel.openMediaCategory(MediaType.VIDEO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_videos")
                    )
                    ManagementGridCard(
                        title = "Photos",
                        subtitle = "$photoCount items",
                        icon = Icons.Default.Image,
                        accentColor = CyanAccent,
                        onClick = { viewModel.openMediaCategory(MediaType.PHOTO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_photos")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ManagementGridCard(
                        title = "Music",
                        subtitle = "$musicCount songs",
                        icon = Icons.Default.MusicNote,
                        accentColor = Color(0xFF60A5FA),
                        onClick = { viewModel.openMediaCategory(MediaType.AUDIO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_music")
                    )
                    ManagementGridCard(
                        title = "All Files",
                        subtitle = "$allFilesCount files",
                        icon = Icons.Default.Folder,
                        accentColor = NeonEmerald,
                        onClick = { viewModel.openMediaCategory(null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_all_files")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ManagementGridCard(
                        title = "TV Remote",
                        subtitle = "PSP & Controls",
                        icon = Icons.Default.Tv,
                        accentColor = Color(0xFFA855F7),
                        onClick = {
                            viewModel.setRemoteTab(1)
                            onNavigateToRemote()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_open_psp_gamepad")
                    )
                    ManagementGridCard(
                        title = "Folder Privacy",
                        subtitle = if (totalFoldersCount > 0) "$allowedFoldersCount/$totalFoldersCount shared" else "Manage access",
                        icon = Icons.Default.Folder,
                        accentColor = AmberPending,
                        onClick = { viewModel.setShowFolderPrivacySheet(true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_folder_privacy_tile")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ManagementGridCard(
                        title = "Movie Player",
                        subtitle = "Turbo 5m/10m Skip",
                        icon = Icons.Default.FastForward,
                        accentColor = ElectricYellow,
                        onClick = onNavigateToPlayer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_open_player")
                    )
                    ManagementGridCard(
                        title = "Web Browser",
                        subtitle = "Cast & VPN Shield",
                        icon = Icons.Default.Public,
                        accentColor = CyanAccent,
                        onClick = onNavigateToBrowser,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_open_browser")
                    )
                }
            }
        }
    }

    if (showPrivacySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.setShowFolderPrivacySheet(false) },
            sheetState = sheetState,
            containerColor = DarkSurface
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                FolderPrivacyCard(
                    viewModel = viewModel,
                    onSaved = { viewModel.setShowFolderPrivacySheet(false) }
                )
            }
        }
    }
}

@Composable
private fun ManagementGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        modifier = modifier
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
