package com.simpleworship.app.server

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.net.Inet4Address
import java.net.NetworkInterface

object NetworkUtils {
    fun getLocalIpAddress(context: Context): String {
        // Prefer active Wi-Fi / Ethernet link addresses first
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork
            val caps = cm.getNetworkCapabilities(network)
            if (caps != null &&
                (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
            ) {
                val linkProps = cm.getLinkProperties(network)
                val ipv4 = linkProps?.linkAddresses
                    ?.map { it.address }
                    ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
                if (ipv4 != null) return ipv4.hostAddress ?: "127.0.0.1"
            }
        }

        // Fallback scan across network interfaces (covers Wi-Fi hotspot / AP interfaces)
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces().toList()
            val candidates = mutableListOf<Pair<Int, String>>()
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                val name = intf.name.lowercase()
                val priority = when {
                    name.startsWith("wlan") -> 0
                    name.startsWith("ap") || name.startsWith("swlan") -> 1
                    name.startsWith("eth") -> 2
                    else -> 3
                }
                for (addr in intf.inetAddresses.toList()) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val host = addr.hostAddress ?: continue
                        if (!host.startsWith("127.")) {
                            candidates.add(priority to host)
                        }
                    }
                }
            }
            candidates.minByOrNull { it.first }?.second ?: "127.0.0.1"
        }.getOrDefault("127.0.0.1")
    }
}
