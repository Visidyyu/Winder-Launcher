package com.biasense.app.network

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

object NetworkBoostHelper {

    fun carrierName(context: Context): String {
        return runCatching {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val n = tm?.networkOperatorName?.trim().orEmpty()
            if (n.isNotBlank()) n else tm?.simOperatorName?.trim().orEmpty()
        }.getOrNull().orEmpty().ifBlank { "—" }
    }

    @SuppressLint("MissingPermission")
    fun scanAccessPoints(context: Context): List<WifiApInfo> {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return emptyList()
        if (!wm.isWifiEnabled) return emptyList()
        @Suppress("DEPRECATION")
        val started = wm.startScan()
        if (!started) {
            // Scan may be throttled; still return last cached scanResults below.
        }
        val raw = try {
            wm.scanResults ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
        @Suppress("DEPRECATION")
        return raw
            .filter { it.SSID.isNotBlank() }
            .groupBy { it.SSID }
            .mapNotNull { (_, list) -> list.maxByOrNull { it.level } }
            .sortedByDescending { it.level }
            .map { r ->
                @Suppress("DEPRECATION")
                WifiApInfo(
                    ssid = r.SSID.replace("\"", ""),
                    levelDbm = r.level,
                    frequencyMhz = r.frequency,
                    capabilities = r.capabilities ?: ""
                )
            }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            fine || coarse
        } else {
            fine
        }
    }
}
