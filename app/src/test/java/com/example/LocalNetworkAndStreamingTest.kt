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
}

