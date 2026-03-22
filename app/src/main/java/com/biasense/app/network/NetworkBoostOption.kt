package com.biasense.app.network

/** Keys for network "Apply" checklist (stored in profile). */
object NetworkBoostOption {
    const val SCAN_WIFI = "scan_wifi"
    const val CARRIER_INFO = "carrier_info"
    const val WIFI_PANEL = "wifi_panel"
    const val BATTERY = "battery"
    const val MOBILE_DATA = "mobile_data"
    const val NOTIFICATIONS = "notif"
    const val GAME_SETTINGS = "game_settings"

    val defaults: Set<String> = setOf(
        CARRIER_INFO,
        SCAN_WIFI,
        WIFI_PANEL,
        BATTERY,
        MOBILE_DATA,
        NOTIFICATIONS,
        GAME_SETTINGS
    )
}
