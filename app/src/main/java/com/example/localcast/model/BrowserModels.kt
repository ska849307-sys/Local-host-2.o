package com.example.localcast.model

import java.util.Locale

data class VpnServer(
    val id: String,
    val country: String,
    val countryCode: String = "",
    val flagEmoji: String,
    val city: String,
    val latencyMs: Int,
    val loadPercent: Int,
    val ip: String,
    val protocol: String = "OpenVPN (UDP/TCP)",
    val port: Int = 0,
    val hostname: String = "",
    val speedMbps: Float = 0f,
    val sessions: Int = 0,
    val uptimeHours: Long = 0L,
    val score: Long = 0L,
    val operator: String = "",
    val ovpnBase64: String = "",
    val isLiveVerified: Boolean = false,
    val verifiedExitIp: String = "",
    val connectionMode: String = "DIRECT"
) {
    val formattedSpeed: String
        get() = if (speedMbps > 0f) {
            String.format(Locale.US, "%.1f Mbps", speedMbps)
        } else {
            "—"
        }

    val formattedPing: String
        get() = if (latencyMs > 0) "${latencyMs}ms" else "—"
}

data class VpnState(
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val connectingMessage: String = "",
    val selectedServer: VpnServer? = null,
    val liveServers: List<VpnServer> = emptyList(),
    val isLoadingServers: Boolean = false,
    val serverFetchError: String? = null,
    val lastUpdatedMs: Long = 0L,
    val selectedCountryFilter: String = "ALL",
    val statusMessage: String? = null,
    val openVpnInstalled: Boolean = false,
    val openVpnAppName: String? = null,
    val activeVpnInterfaceName: String? = null,
    val connectedCountry: String = "",
    val connectedCountryCode: String = "",
    val connectedFlag: String = "",
    val connectedIp: String = "",
    val connectedPingMs: Int = 0,
    val showSuccessPopup: Boolean = false,
    val dataEncryptedBytes: Long = 0L,
    val connectionDurationSec: Long = 0L,
    val killSwitchEnabled: Boolean = true,
    val adBlockerEnabled: Boolean = true,
    val secureDnsProvider: String = "Cloudflare 1.1.1.1 (Encrypted DoH)"
) {
    val availableCountries: List<Pair<String, Int>>
        get() = liveServers
            .groupBy { it.country }
            .entries
            .sortedWith(compareByDescending<Map.Entry<String, List<VpnServer>>> { it.value.size }.thenBy { it.key })
            .map { it.key to it.value.size }

    val filteredServers: List<VpnServer>
        get() = if (selectedCountryFilter == "ALL") {
            liveServers
        } else {
            liveServers.filter { it.country.equals(selectedCountryFilter, ignoreCase = true) }
        }
}

val defaultVpnServers: List<VpnServer> = emptyList()

data class WifiState(
    val ssid: String = "Wi-Fi Connected",
    val bssid: String = "Local Network",
    val signalLevelBars: Int = 4,
    val rssiDbm: Int = -54,
    val frequencyBand: String = "5 GHz (Ultra High Speed)",
    val linkSpeedMbps: Int = 433,
    val localIp: String = "192.168.1.100",
    val gateway: String = "192.168.1.1",
    val dnsPrimary: String = "1.1.1.1 (Cloudflare Ultra)",
    val isDnsOptimized: Boolean = true,
    val isTestingSpeed: Boolean = false,
    val downloadSpeedMbps: Float = 88.5f,
    val uploadSpeedMbps: Float = 42.0f,
    val pingMs: Int = 14,
    val jitterMs: Int = 2
)

data class BrowserBookmark(
    val id: String,
    val title: String,
    val url: String,
    val category: String,
    val badge: String = ""
)

val defaultBrowserBookmarks = listOf(
    BrowserBookmark("google", "Google Search", "https://www.google.com", "Search", "Top"),
    BrowserBookmark("youtube", "YouTube", "https://www.youtube.com", "Video", "4K"),
    BrowserBookmark("wikipedia", "Wikipedia", "https://www.wikipedia.org", "Knowledge", "Wiki"),
    BrowserBookmark("archive_movies", "Internet Archive Movies", "https://archive.org/details/movies", "Movies", "Free"),
    BrowserBookmark("fast", "Fast.com Speedtest", "https://fast.com", "Tools", "Speed"),
    BrowserBookmark("news", "Google News", "https://news.google.com", "News", "Live"),
    BrowserBookmark("github", "GitHub", "https://github.com", "Dev", "Code"),
    BrowserBookmark("reddit", "Reddit", "https://reddit.com", "Community", "Web")
)
