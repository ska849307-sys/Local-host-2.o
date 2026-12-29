package com.example.localcast.network

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.util.Base64
import android.util.Log
import androidx.core.content.FileProvider
import com.example.localcast.model.VpnServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Fetches real, live, free public volunteer VPN servers from VPNGate (University of Tsukuba),
 * parses real OpenVPN (.ovpn) profiles, probes real TCP latency, detects active Android system
 * VPN tunnels, and launches profiles directly into OpenVPN clients.
 */
object VpnGateRepository {

    private const val TAG = "VpnGateRepository"
    private const val CACHE_FILE_NAME = "vpngate_live_cache.csv"
    private const val OPENVPN_PROFILES_DIR = "vpn_profiles"

    private val API_ENDPOINTS = listOf(
        "https://www.vpngate.net/api/iphone/",
        "http://www.vpngate.net/api/iphone/"
    )

    private val KNOWN_OPENVPN_PACKAGES = listOf(
        "net.openvpn.openvpn" to "OpenVPN Connect",
        "de.blinkt.openvpn" to "OpenVPN for Android"
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    data class FetchResult(
        val servers: List<VpnServer>,
        val fromCache: Boolean,
        val updatedAtMs: Long,
        val error: String? = null
    )

    data class OpenVpnClientInfo(
        val isInstalled: Boolean,
        val packageName: String? = null,
        val appName: String? = null
    )

    sealed class ConnectLaunchResult {
        data class Launched(val appName: String, val fileName: String) : ConnectLaunchResult()
        data class OpenVpnMissing(val fileName: String) : ConnectLaunchResult()
        data class Failed(val message: String) : ConnectLaunchResult()
    }

    suspend fun fetchLiveServers(context: Context, forceRefresh: Boolean = false): FetchResult =
        withContext(Dispatchers.IO) {
            val cacheFile = File(context.filesDir, CACHE_FILE_NAME)

            // Serve fresh cache (< 10 minutes) if not forcing refresh
            if (!forceRefresh && cacheFile.exists()) {
                val ageMs = System.currentTimeMillis() - cacheFile.lastModified()
                if (ageMs in 0..(10 * 60 * 1000L)) {
                    val cached = runCatching { parseCsv(cacheFile.readText(Charsets.UTF_8)) }.getOrDefault(emptyList())
                    if (cached.isNotEmpty()) {
                        return@withContext FetchResult(
                            servers = cached,
                            fromCache = true,
                            updatedAtMs = cacheFile.lastModified()
                        )
                    }
                }
            }

            var lastError: String? = null
            for (endpoint in API_ENDPOINTS) {
                try {
                    val request = Request.Builder()
                        .url(endpoint)
                        .header("User-Agent", "Mozilla/5.0 (Android; LocalCast VPN Directory)")
                        .build()
                    httpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            lastError = "VPNGate HTTP ${response.code}"
                            return@use
                        }
                        val body = response.body?.string().orEmpty()
                        val parsed = parseCsv(body)
                        if (parsed.isNotEmpty()) {
                            runCatching { cacheFile.writeText(body, Charsets.UTF_8) }
                            return@withContext FetchResult(
                                servers = parsed,
                                fromCache = false,
                                updatedAtMs = System.currentTimeMillis()
                            )
                        } else {
                            lastError = "VPNGate returned no OpenVPN servers"
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Fetch failed for $endpoint: ${e.message}")
                    lastError = e.message ?: "Network error"
                }
            }

            // Fallback to stale cache if offline or VPNGate temporarily blocked
            if (cacheFile.exists()) {
                val cached = runCatching { parseCsv(cacheFile.readText(Charsets.UTF_8)) }.getOrDefault(emptyList())
                if (cached.isNotEmpty()) {
                    return@withContext FetchResult(
                        servers = cached,
                        fromCache = true,
                        updatedAtMs = cacheFile.lastModified(),
                        error = "Using cached server list ($lastError)"
                    )
                }
            }

            FetchResult(
                servers = emptyList(),
                fromCache = false,
                updatedAtMs = 0L,
                error = lastError ?: "Unable to reach VPNGate public directory"
            )
        }

    fun parseCsv(rawCsv: String): List<VpnServer> {
        val result = ArrayList<VpnServer>(128)
        val lines = rawCsv.lineSequence()
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("*") || trimmed.startsWith("#")) continue
            val cols = trimmed.split(",", limit = 15)
            if (cols.size < 15) continue

            val hostname = cols[0].trim()
            val ip = cols[1].trim()
            val score = cols[2].trim().toLongOrNull() ?: 0L
            val ping = cols[3].trim().toIntOrNull() ?: -1
            val speedBps = cols[4].trim().toLongOrNull() ?: 0L
            val countryLong = cols[5].trim()
            val countryShort = cols[6].trim().uppercase(Locale.US)
            val numSessions = cols[7].trim().toIntOrNull() ?: 0
            val uptimeMs = cols[8].trim().toLongOrNull() ?: 0L
            val operator = cols[12].trim()
            val ovpnBase64 = cols[14].trim()

            if (ip.isBlank() || countryLong.isBlank() || ovpnBase64.length < 40) continue

            val decodedPreview = runCatching {
                val bytes = Base64.decode(ovpnBase64, Base64.DEFAULT)
                String(bytes, Charsets.UTF_8)
            }.getOrDefault("")
            if (decodedPreview.isBlank()) continue

            val proto = extractDirective(decodedPreview, "proto")?.uppercase(Locale.US) ?: "TCP/UDP"
            val port = extractRemotePort(decodedPreview)
            val speedMbps = (speedBps.toDouble() / 1_000_000.0).toFloat()
            val uptimeHours = (uptimeMs / 3_600_000L).coerceAtLeast(0L)
            val estimatedLoad = (numSessions.coerceAtMost(200) * 100 / 200).coerceIn(5, 99)

            result.add(
                VpnServer(
                    id = "${countryShort}_${ip}_${port}",
                    country = countryLong,
                    countryCode = countryShort,
                    flagEmoji = isoCodeToFlagEmoji(countryShort),
                    city = buildString {
                        append(hostname.ifBlank { ip })
                        if (port > 0) append(" • $proto:$port")
                    },
                    latencyMs = if (ping >= 0) ping else 0,
                    loadPercent = estimatedLoad,
                    ip = ip,
                    protocol = if (port > 0) "OpenVPN $proto :$port" else "OpenVPN $proto",
                    port = port,
                    hostname = hostname,
                    speedMbps = speedMbps,
                    sessions = numSessions,
                    uptimeHours = uptimeHours,
                    score = score,
                    operator = operator,
                    ovpnBase64 = ovpnBase64,
                    isLiveVerified = true
                )
            )
        }

        // Deduplicate by IP+port and rank by highest speed & quality score
        return result
            .distinctBy { it.id }
            .sortedWith(compareByDescending<VpnServer> { it.score }.thenByDescending { it.speedMbps })
    }

    private fun extractDirective(ovpn: String, key: String): String? {
        for (line in ovpn.lineSequence()) {
            val t = line.trim()
            if (t.startsWith("$key ", ignoreCase = true)) {
                return t.substringAfter(" ").trim().substringBefore(" ")
            }
        }
        return null
    }

    private fun extractRemotePort(ovpn: String): Int {
        for (line in ovpn.lineSequence()) {
            val t = line.trim()
            if (t.startsWith("remote ", ignoreCase = true)) {
                val parts = t.split(Regex("\\s+"))
                if (parts.size >= 3) {
                    return parts[2].toIntOrNull() ?: 0
                }
            }
        }
        return 0
    }

    fun isoCodeToFlagEmoji(code: String): String {
        val upper = code.trim().uppercase(Locale.US)
        if (upper.length != 2 || upper[0] !in 'A'..'Z' || upper[1] !in 'A'..'Z') return "🌐"
        val first = Character.codePointAt(upper, 0) - 0x41 + 0x1F1E6
        val second = Character.codePointAt(upper, 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    suspend fun probeRealPingMs(server: VpnServer): Int = withContext(Dispatchers.IO) {
        val portsToTry = listOfNotNull(
            server.port.takeIf { it > 0 },
            443,
            1194
        ).distinct()
        for (port in portsToTry) {
            try {
                val start = SystemClock.elapsedRealtime()
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(server.ip, port), 3500)
                }
                return@withContext (SystemClock.elapsedRealtime() - start).toInt().coerceAtLeast(1)
            } catch (_: Exception) {}
        }
        -1
    }

    fun isSystemVpnActive(context: Context): Pair<Boolean, String?> {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false to null
            val active = cm.activeNetwork
            val caps = active?.let { cm.getNetworkCapabilities(it) }
            if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
                val linkProps = cm.getLinkProperties(active)
                return true to (linkProps?.interfaceName ?: "tun0")
            }
            // Fallback: check all networks in case activeNetwork didn't flag VPN yet
            @Suppress("DEPRECATION")
            val allNetworks = cm.allNetworks
            for (network in allNetworks) {
                val nc = cm.getNetworkCapabilities(network)
                if (nc?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
                    val lp = cm.getLinkProperties(network)
                    return true to (lp?.interfaceName ?: "tun0")
                }
            }
            false to null
        } catch (_: Exception) {
            false to null
        }
    }

    fun detectOpenVpnClient(context: Context): OpenVpnClientInfo {
        val pm = context.packageManager
        for ((pkg, label) in KNOWN_OPENVPN_PACKAGES) {
            val installed = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            } catch (_: PackageManager.NameNotFoundException) {
                false
            } catch (_: Exception) {
                false
            }
            if (installed) {
                return OpenVpnClientInfo(isInstalled = true, packageName = pkg, appName = label)
            }
        }
        return OpenVpnClientInfo(isInstalled = false)
    }

    fun writeOvpnProfile(context: Context, server: VpnServer): File? {
        if (server.ovpnBase64.isBlank()) return null
        return try {
            val decoded = Base64.decode(server.ovpnBase64, Base64.DEFAULT)
            val dir = File(context.cacheDir, OPENVPN_PROFILES_DIR)
            if (!dir.exists()) dir.mkdirs()
            val safeCountry = server.countryCode.ifBlank { "vpn" }.replace(Regex("[^A-Za-z0-9_-]"), "")
            val safeIp = server.ip.replace(Regex("[^0-9.]"), "_")
            val file = File(dir, "localcast_${safeCountry}_${safeIp}.ovpn")
            file.writeBytes(decoded)
            file
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing .ovpn profile: ${e.message}")
            null
        }
    }

    fun connectWithOpenVpn(context: Context, server: VpnServer): ConnectLaunchResult {
        val file = writeOvpnProfile(context, server)
            ?: return ConnectLaunchResult.Failed("Invalid OpenVPN config for ${server.country}")

        val client = detectOpenVpnClient(context)
        if (!client.isInstalled || client.packageName == null) {
            return ConnectLaunchResult.OpenVpnMissing(file.name)
        }

        return try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/x-openvpn-profile")
                setPackage(client.packageName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ConnectLaunchResult.Launched(
                appName = client.appName ?: "OpenVPN",
                fileName = file.name
            )
        } catch (e: ActivityNotFoundException) {
            shareOvpnProfile(context, server)
            ConnectLaunchResult.Launched(
                appName = "System Share",
                fileName = file.name
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed launching OpenVPN: ${e.message}")
            ConnectLaunchResult.Failed(e.message ?: "Unable to launch OpenVPN")
        }
    }

    fun shareOvpnProfile(context: Context, server: VpnServer): Boolean {
        val file = writeOvpnProfile(context, server) ?: return false
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/x-openvpn-profile"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "LocalCast Free VPN - ${server.country} (${server.ip})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Open / Share .ovpn Profile").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Share .ovpn failed: ${e.message}")
            false
        }
    }

    fun openOpenVpnStorePage(context: Context) {
        val pkg = "de.blinkt.openvpn"
        try {
            val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(market)
        } catch (_: Exception) {
            try {
                val web = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(web)
            } catch (_: Exception) {}
        }
    }
}
