package com.example.localcast.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetAddress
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

    fun getLocalIpAddresses(): List<NetworkInterfaceInfo> {
        val results = mutableListOf<NetworkInterfaceInfo>()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return results
            for (intf in interfaces) {
                if (intf.isLoopback || !intf.isUp) continue
                val addrs = intf.inetAddresses
                for (addr in addrs) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val hostAddress = addr.hostAddress ?: continue
                        val name = intf.name.lowercase()
                        val isHotspot = name.contains("ap") || name.contains("wlan") && hostAddress.startsWith("192.168.43")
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
        val list = getLocalIpAddresses()
        // Prioritize hotspot IP (commonly 192.168.43.x) or active wlan
        val hotspot = list.firstOrNull { it.isHotspot }
        if (hotspot != null) return hotspot.ipAddress
        val wifi = list.firstOrNull { it.name.startsWith("wlan") }
        if (wifi != null) return wifi.ipAddress
        return list.firstOrNull()?.ipAddress ?: "192.168.43.1"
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
