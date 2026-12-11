package com.example

import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import com.example.localcast.model.PlaybackProgress
import com.example.localcast.model.getVideoResumeKey
import com.example.localcast.network.LocalNetworkManager
import com.example.localcast.remote.TvRemoteAction
import com.example.localcast.remote.TvRemoteCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalNetworkAndStreamingTest {

    @Test
    fun localNetworkManager_blocksCellularClatAndPrioritizesWifiAndHotspot() {
        assertTrue(LocalNetworkManager.isBlockedInterface("v4-rmnet_data0", "192.0.0.4"))
        assertTrue(LocalNetworkManager.isBlockedInterface("rmnet_data1", "10.120.5.3"))
        assertTrue(LocalNetworkManager.isBlockedInterface("tun0", "10.8.0.2"))
        assertTrue(LocalNetworkManager.isBlockedInterface("wlan0", "192.0.0.4"))
        assertFalse(LocalNetworkManager.isBlockedInterface("wlan0", "192.168.1.45"))

        val withWifiAndCellular = listOf(
            LocalNetworkManager.NetworkInterfaceInfo("v4-rmnet_data0", "Cellular", "192.0.0.4", isHotspot = false),
            LocalNetworkManager.NetworkInterfaceInfo("wlan0", "Wi-Fi (wlan0)", "192.168.1.45", isHotspot = false)
        )
        assertEquals("192.168.1.45", LocalNetworkManager.selectBestIpAddress(withWifiAndCellular))

        val withHotspotAndWifi = listOf(
            LocalNetworkManager.NetworkInterfaceInfo("wlan0", "Wi-Fi (wlan0)", "192.168.1.45", isHotspot = false),
            LocalNetworkManager.NetworkInterfaceInfo("ap0", "Hotspot (ap0)", "192.168.43.1", isHotspot = true)
        )
        assertEquals("192.168.43.1", LocalNetworkManager.selectBestIpAddress(withHotspotAndWifi))
    }

    @Test
    fun mediaModels_resumeKeyAndFormattingWorkAccurately() {
        val itemWithSize = MediaItem(
            id = "saf_123",
            name = "Jailer_2_[Hindi]_1080P.mp4",
            type = MediaType.VIDEO,
            sizeBytes = 294_900_000L,
            durationMs = 2_299_000L,
            contentUri = "content://media/external/video/media/123"
        )
        assertEquals("Jailer_2_[Hindi]_1080P.mp4_294900000", getVideoResumeKey(itemWithSize))
        assertEquals("38:19", itemWithSize.formattedDuration)

        val itemWithoutSize = MediaItem(
            id = "saf_unknown",
            name = "Clip.mp4",
            type = MediaType.VIDEO,
            sizeBytes = 0L
        )
        assertEquals("saf_unknown", getVideoResumeKey(itemWithoutSize))

        val progress = PlaybackProgress(
            videoKey = getVideoResumeKey(itemWithSize),
            videoId = itemWithSize.id,
            videoName = itemWithSize.name,
            positionMs = 12_000L,
            durationMs = 60_000L
        )
        assertEquals("00:12", progress.formattedPosition)
        assertEquals("01:00", progress.formattedDuration)
    }

    @Test
    fun tvRemoteProtocol_hasDistinctCodesAndValidActionNames() {
        val codes = TvRemoteAction.values().map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        assertTrue(codes.contains("INPUT_TEXT"))
        assertTrue(codes.contains("GAME_CROSS"))
        assertTrue(codes.contains("NAVIGATE_SCREEN"))
        val cmd = TvRemoteCommand(action = TvRemoteAction.INPUT_TEXT, text = "Jailer 2 Hindi")
        assertEquals(TvRemoteAction.INPUT_TEXT, cmd.action)
        assertEquals("Jailer 2 Hindi", cmd.text)
    }

    @Test
    fun playerFactoryHelper_classifiesFallbackAndNetworkErrorsAccurately() {
        val containerCode = androidx.media3.common.PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED
        val containerCause = RuntimeException("None of the available extractors could read the stream.")
        assertTrue(com.example.localcast.util.PlayerFactoryHelper.shouldTryNativeMediaPlayerFallback(containerCode, containerCause))
        assertFalse(com.example.localcast.util.PlayerFactoryHelper.isNetworkOrIoError(containerCode, containerCause))
        val containerMsg = com.example.localcast.util.PlayerFactoryHelper.formatPlaybackError(
            errorCode = containerCode,
            cause = containerCause
        )
        assertTrue(containerMsg.contains("Unsupported video container format", ignoreCase = true))

        val timeoutCode = androidx.media3.common.PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT
        val timeoutCause = java.net.SocketTimeoutException("Read timed out")
        assertTrue(com.example.localcast.util.PlayerFactoryHelper.isNetworkOrIoError(timeoutCode, timeoutCause))
        assertFalse(com.example.localcast.util.PlayerFactoryHelper.shouldTryNativeMediaPlayerFallback(timeoutCode, timeoutCause))
        val timeoutMsg = com.example.localcast.util.PlayerFactoryHelper.formatPlaybackError(
            errorCode = timeoutCode,
            cause = timeoutCause
        )
        assertTrue(timeoutMsg.contains("Connection to phone interrupted", ignoreCase = true))
    }

    @Test
    fun downloadSpeedTracker_tracksRealInstantaneousSaveSpeed() {
        val tracker = com.example.localcast.storage.DownloadSpeedTracker(windowMs = 1_500L)
        tracker.reset(initialTimestampMs = 1_000L)

        // 10 MB written in 0.5 seconds -> 20 MB/s
        val speed1 = tracker.record(totalBytesWritten = 10L * 1024L * 1024L, nowMs = 1_500L)
        assertEquals(20L * 1024L * 1024L, speed1)

        // Next 2 seconds pass with only 2 MB more written -> sliding window drops old fast burst and shows true real speed!
        tracker.record(totalBytesWritten = 11L * 1024L * 1024L, nowMs = 2_500L)
        val speed2 = tracker.record(totalBytesWritten = 12L * 1024L * 1024L, nowMs = 3_500L)
        assertEquals(1L * 1024L * 1024L, speed2)
    }

    @Test
    fun storageLocationHelper_detectsSdCardPresenceAndSpaceChecks() {
        val internalOnly = listOf(
            com.example.localcast.storage.DownloadStorageOption(
                id = "internal_primary",
                type = com.example.localcast.storage.DownloadStorageType.INTERNAL,
                label = "Internal Storage",
                subtitle = "TV Built-in Storage",
                directory = java.io.File("/tmp/internal"),
                freeBytes = 4L * 1024L * 1024L * 1024L,
                totalBytes = 16L * 1024L * 1024L * 1024L
            )
        )
        assertFalse(com.example.localcast.storage.StorageLocationHelper.hasRemovableSdCard(internalOnly))
        assertEquals("4.0 GB", internalOnly[0].formattedFreeSpace)
        assertTrue(internalOnly[0].hasEnoughSpace(1_000_000_000L))
        assertFalse(internalOnly[0].hasEnoughSpace(5_000_000_000L))

        val withSdCard = internalOnly + com.example.localcast.storage.DownloadStorageOption(
            id = "sd_card_1",
            type = com.example.localcast.storage.DownloadStorageType.SD_CARD,
            label = "SD Card",
            subtitle = "External Removable Storage",
            directory = java.io.File("/tmp/sdcard"),
            freeBytes = 28L * 1024L * 1024L * 1024L,
            totalBytes = 64L * 1024L * 1024L * 1024L
        )
        assertTrue(com.example.localcast.storage.StorageLocationHelper.hasRemovableSdCard(withSdCard))
        assertEquals("SD Card", withSdCard[1].shortLabel)
    }

    @Test
    fun pspHudState_supportsAll12ButtonsPresetsClampingAndPersistenceRoundTrip() {
        val initial = com.example.localcast.model.PspHudState()
        assertEquals(com.example.localcast.model.PspHudPreset.HUD_1, initial.activePreset)
        assertEquals(13, com.example.localcast.model.PspHudButtonId.entries.size)

        // Customize Cross, L2, and Analog in HUD 2 (including out-of-range clamping check)
        val editedHud2 = initial.layoutFor(com.example.localcast.model.PspHudPreset.HUD_2)
            .updateButton(com.example.localcast.model.PspHudButtonId.CROSS) {
                it.copy(xFraction = 0.79f, yFraction = 0.66f, sizePercent = 250, opacityPercent = -10, visible = false)
            }
            .updateButton(com.example.localcast.model.PspHudButtonId.L2) {
                it.copy(xFraction = 0.22f, yFraction = 0.16f, sizePercent = 145, opacityPercent = 65, visible = true)
            }
            .updateButton(com.example.localcast.model.PspHudButtonId.ANALOG) {
                it.copy(sizePercent = 10, opacityPercent = 120)
            }

        val updatedState = initial
            .copy(activePreset = com.example.localcast.model.PspHudPreset.HUD_2)
            .withPresetLayout(com.example.localcast.model.PspHudPreset.HUD_2, editedHud2)

        // Persist to JSON and restore as on app restart
        val serialized = updatedState.toJsonString()
        val restored = com.example.localcast.model.PspHudState.fromJsonString(serialized)

        assertEquals(com.example.localcast.model.PspHudPreset.HUD_2, restored.activePreset)
        val cross = restored.currentLayout.getButton(com.example.localcast.model.PspHudButtonId.CROSS)
        assertEquals(0.79f, cross.xFraction, 0.001f)
        assertEquals(0.66f, cross.yFraction, 0.001f)
        assertEquals(200, cross.sizePercent) // clamped to 200%
        assertEquals(0, cross.opacityPercent) // clamped to 0%
        assertFalse(cross.visible)

        val l2 = restored.currentLayout.getButton(com.example.localcast.model.PspHudButtonId.L2)
        assertEquals(145, l2.sizePercent)
        assertEquals(65, l2.opacityPercent)
        assertTrue(l2.visible)

        val analog = restored.currentLayout.getButton(com.example.localcast.model.PspHudButtonId.ANALOG)
        assertEquals(20, analog.sizePercent) // clamped to 20%
        assertEquals(100, analog.opacityPercent) // clamped to 100%

        // Ensure HUD 1 remained independent & untouched
        val hud1Cross = restored.layoutFor(com.example.localcast.model.PspHudPreset.HUD_1)
            .getButton(com.example.localcast.model.PspHudButtonId.CROSS)
        assertTrue(hud1Cross.visible)
        assertEquals(100, hud1Cross.sizePercent)
    }
}



