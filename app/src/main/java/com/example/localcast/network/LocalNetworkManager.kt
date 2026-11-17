package com.example.localcast.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

object LocalNetworkManager {

    data class NetworkInterfaceInfo(
        val name: String,
        val displayName: String,
        val ipAddress: String,
        val isHotspot: Boolean
    )

    private val blockedInterfacePrefixes = listOf(
        "rmnet", "r_rmnet", "v4-rmnet", "v4-", "clat", "ccmni", "pdp",
        "tun", "tap", "ppp", "dummy", "sit", "ip6tnl", "ip_vti", "epdg", "lo"
    )

    internal fun isBlockedInterface(interfaceName: String, hostAddress: String): Boolean {
        val lower = interfaceName.trim().lowercase()
        if (blockedInterfacePrefixes.any { lower.startsWith(it) || lower.contains("rmnet") || lower.contains("clat") }) {
            return true
        }
        // RFC 7335 IPv4 Service Continuity Prefix (192.0.0.0/24) used by cellular 464XLAT (e.g., 192.0.0.4)
        if (hostAddress.startsWith("192.0.0.") || hostAddress.startsWith("169.254.") || hostAddress.startsWith("127.")) {
            return true
        }
        return false
    }

    internal fun isHotspotInterface(interfaceName: String, hostAddress: String): Boolean {
        val lower = interfaceName.trim().lowercase()
        return lower.startsWith("ap") ||
            lower.startsWith("swlan") ||
            lower.startsWith("softap") ||
            lower.contains("tether") ||
            lower == "wlan1" ||
            hostAddress.startsWith("192.168.43.") ||
            hostAddress.startsWith("192.168.49.") ||
            hostAddress.startsWith("192.168.137.")
    }

    internal fun selectBestIpAddress(interfaces: List<NetworkInterfaceInfo>): String {
        val valid = interfaces.filterNot { isBlockedInterface(it.name, it.ipAddress) }
        val hotspot = valid.firstOrNull { it.isHotspot }
        if (hotspot != null) return hotspot.ipAddress

        val wifiPrivate = valid.firstOrNull {
            val n = it.name.lowercase()
            (n.startsWith("wlan") || n.startsWith("eth") || n.startsWith("en")) &&
                isPrivateLanIp(it.ipAddress)
        }
        if (wifiPrivate != null) return wifiPrivate.ipAddress

        val wifiAny = valid.firstOrNull {
            val n = it.name.lowercase()
            n.startsWith("wlan") || n.startsWith("eth") || n.startsWith("en")
        }
        if (wifiAny != null) return wifiAny.ipAddress

        val anyPrivate = valid.firstOrNull { isPrivateLanIp(it.ipAddress) }
        if (anyPrivate != null) return anyPrivate.ipAddress

        return valid.firstOrNull()?.ipAddress ?: "127.0.0.1"
    }

    private fun isPrivateLanIp(ip: String): Boolean {
        if (ip.startsWith("192.168.") || ip.startsWith("10.")) return true
        if (ip.startsWith("172.")) {
            val second = ip.removePrefix("172.").substringBefore('.').toIntOrNull() ?: return false
            return second in 16..31
        }
        return false
    }

    fun getLocalIpAddresses(): List<NetworkInterfaceInfo> {
        val results = mutableListOf<NetworkInterfaceInfo>()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return results
            for (intf in interfaces) {
                if (intf.isLoopback || !intf.isUp) continue
                val addrs = intf.inetAddresses
                for (addr in addrs) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                        val hostAddress = addr.hostAddress ?: continue
                        if (isBlockedInterface(intf.name, hostAddress)) continue
                        val name = intf.name.lowercase()
                        val isHotspot = isHotspotInterface(name, hostAddress)
                        results.add(
                            NetworkInterfaceInfo(
                                name = intf.name,
                                displayName = when {
                                    isHotspot -> "Hotspot (${intf.name})"
                                    name.startsWith("wlan") -> "Wi-Fi (${intf.name})"
                                    name.startsWith("eth") -> "Ethernet (${intf.name})"
                                    else -> "Local (${intf.name})"
                                },
                                ipAddress = hostAddress,
                                isHotspot = isHotspot
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
        }
        return results
    }

    fun getPrimaryIpAddress(): String {
        return selectBestIpAddress(getLocalIpAddresses())
    }

    fun isPortAvailable(port: Int): Boolean {
        return try {
            ServerSocket(port).use { true }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun testPing(ip: String, port: Int, timeoutMs: Int = 1500): Long = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        try {
            Socket().use { socket ->
                socket.connect(java.net.InetSocketAddress(ip, port), timeoutMs)
                System.currentTimeMillis() - start
            }
        } catch (_: Exception) {
            -1L
        }
    }
}
