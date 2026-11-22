package com.example.localcast.model

import java.util.Locale

data class VpnServer(
    val id: String,
    val country: String,
    val flagEmoji: String,
    val city: String,
    val latencyMs: Int,
    val loadPercent: Int,
    val ip: String,
    val protocol: String = "WireGuard / AES-256"
)

data class VpnState(
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val selectedServer: VpnServer = defaultVpnServers.first(),
    val dataEncryptedBytes: Long = 0L,
    val connectionDurationSec: Long = 0L,
    val killSwitchEnabled: Boolean = true,
    val adBlockerEnabled: Boolean = true,
    val secureDnsProvider: String = "Cloudflare 1.1.1.1 (Encrypted DoH)"
) {
    val formattedData: String
        get() {
            val mb = dataEncryptedBytes.toDouble() / (1024 * 1024)
            return if (mb >= 1024) {
                String.format(Locale.US, "%.2f GB", mb / 1024)
            } else {
                String.format(Locale.US, "%.1f MB", mb)
            }
        }

    val formattedDuration: String
        get() {
            val mins = connectionDurationSec / 60
            val secs = connectionDurationSec % 60
            val hours = mins / 60
            return if (hours > 0) {
                String.format(Locale.US, "%02d:%02d:%02d", hours, mins % 60, secs)
            } else {
                String.format(Locale.US, "%02d:%02d", mins, secs)
            }
        }
}

val defaultVpnServers = listOf(
    VpnServer(
        id = "us-east",
        country = "United States",
        flagEmoji = "🇺🇸",
        city = "New York (Fastest)",
        latencyMs = 24,
        loadPercent = 34,
        ip = "104.28.19.45"
    ),
    VpnServer(
        id = "uk-london",
        country = "United Kingdom",
        flagEmoji = "🇬🇧",
        city = "London (Streaming)",
        latencyMs = 38,
        loadPercent = 42,
        ip = "185.220.101.5"
    ),
    VpnServer(
        id = "de-fra",
        country = "Germany",
        flagEmoji = "🇩🇪",
        city = "Frankfurt (Privacy)",
        latencyMs = 41,
        loadPercent = 29,
        ip = "194.36.191.12"
    ),
    VpnServer(
        id = "sg-sin",
        country = "Singapore",
        flagEmoji = "🇸🇬",
        city = "Singapore (Asia Ultra)",
        latencyMs = 19,
        loadPercent = 31,
        ip = "139.99.120.88"
    ),
    VpnServer(
        id = "jp-tokyo",
        country = "Japan",
        flagEmoji = "🇯🇵",
        city = "Tokyo (Ultra Low Ping)",
        latencyMs = 46,
        loadPercent = 38,
        ip = "163.43.112.9"
    ),
    VpnServer(
        id = "in-mum",
        country = "India",
        flagEmoji = "🇮🇳",
        city = "Mumbai (High Speed)",
        latencyMs = 15,
        loadPercent = 25,
        ip = "103.212.43.20"
    ),
    VpnServer(
        id = "nl-ams",
        country = "Netherlands",
        flagEmoji = "🇳🇱",
        city = "Amsterdam (No Logs)",
        latencyMs = 33,
        loadPercent = 28,
        ip = "195.12.50.21"
    )
)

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
