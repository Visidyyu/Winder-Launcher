package com.biasense.app.network

data class WifiApInfo(
    val ssid: String,
    val levelDbm: Int,
    val frequencyMhz: Int,
    val capabilities: String
)
