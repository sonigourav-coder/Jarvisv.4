package com.example.jarvis.core.common

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TelemetrySnapshot(
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val usedRamGb: Double = 0.0,
    val totalRamGb: Double = 0.0,
    val networkTransport: String = "UNKNOWN",
    val clockTime: String = "--:--:--",
    val deviceModel: String = Build.MODEL ?: "Android",
    val androidVersion: String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
)

object DeviceTelemetryReader {

    fun read(context: Context): TelemetrySnapshot {
        val battery = readBattery(context)
        val ram = readRam(context)
        val net = readNetworkTransport(context)
        val clock = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

        return TelemetrySnapshot(
            batteryPercent = battery.first,
            isCharging = battery.second,
            usedRamGb = ram.first,
            totalRamGb = ram.second,
            networkTransport = net,
            clockTime = clock
        )
    }

    private fun readBattery(context: Context): Pair<Int, Boolean> {
        return try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
            val charging = bm.isCharging
            Pair(level, charging)
        } catch (_: Exception) {
            Pair(0, false)
        }
    }

    private fun readRam(context: Context): Pair<Double, Double> {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val totalGb = info.totalMem / (1024.0 * 1024.0 * 1024.0)
            val availGb = info.availMem / (1024.0 * 1024.0 * 1024.0)
            val usedGb = (totalGb - availGb).coerceAtLeast(0.0)
            Pair(usedGb, totalGb)
        } catch (_: Exception) {
            Pair(0.0, 0.0)
        }
    }

    private fun readNetworkTransport(context: Context): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "OFFLINE"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WIFI"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "CONNECTED"
            }
        } catch (_: Exception) {
            "UNAVAILABLE"
        }
    }
}
