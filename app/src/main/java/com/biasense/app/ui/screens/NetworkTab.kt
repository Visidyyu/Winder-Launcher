package com.biasense.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import com.biasense.app.ui.text.ScrambleText
import com.biasense.app.ui.theme.AccentViolet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.biasense.app.R
import com.biasense.app.data.InstalledApp
import com.biasense.app.data.Profile
import com.biasense.app.network.NetworkBoostHelper
import com.biasense.app.network.NetworkBoostOption
import com.biasense.app.network.WifiApInfo
import com.biasense.app.system.SystemActions
import com.biasense.app.ui.AppViewModel
import androidx.compose.material3.SnackbarHostState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun NetworkTab(
    vm: AppViewModel,
    profile: Profile,
    installed: List<InstalledApp>,
    card: Color,
    onBg: Color,
    muted: Color,
    isDark: Boolean,
    snack: SnackbarHostState,
    scope: CoroutineScope
) {
    val ctx = LocalContext.current
    val btnBg = if (isDark) Color(0xFF2A2A2A) else Color(0xFFF4F4F5)
    val btnBorder = if (isDark) Color(0xFF404040) else Color(0xFFE4E4E7)

    var carrierLabel by remember { mutableStateOf("") }
    var scanResults by remember { mutableStateOf<List<WifiApInfo>>(emptyList()) }
    /** True if the last Apply run included Wi‑Fi scan (show empty-state message when needed). */
    var wifiScanRan by remember { mutableStateOf(false) }
    var showGamePicker by remember { mutableStateOf(false) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            scope.launch {
                val opts = profile.networkBoostOptions
                wifiScanRan = NetworkBoostOption.SCAN_WIFI in opts
                carrierLabel = ""
                scanResults = emptyList()
                runNetworkApply(
                    ctx,
                    snack,
                    opts,
                    profile.networkGamePackage
                ) { c, s -> carrierLabel = c; scanResults = s }
            }
        } else {
            scope.launch { snack.showSnackbar(ctx.getString(R.string.network_need_location)) }
        }
    }

    fun onApply() {
        if (!profile.networkAutoMode) {
            scope.launch { snack.showSnackbar(ctx.getString(R.string.network_need_auto)) }
            return
        }
        if (profile.networkBoostOptions.isEmpty()) {
            scope.launch { snack.showSnackbar(ctx.getString(R.string.network_need_one_option)) }
            return
        }
        val needLoc = NetworkBoostOption.SCAN_WIFI in profile.networkBoostOptions
        if (needLoc && !NetworkBoostHelper.hasLocationPermission(ctx)) {
            permLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            return
        }
        scope.launch {
            val opts = profile.networkBoostOptions
            wifiScanRan = NetworkBoostOption.SCAN_WIFI in opts
            carrierLabel = ""
            scanResults = emptyList()
            runNetworkApply(
                ctx,
                snack,
                opts,
                profile.networkGamePackage
            ) { c, s -> carrierLabel = c; scanResults = s }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        ScrambleText(
            stringResource(R.string.network_tab_title),
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = onBg
        )
        Spacer(Modifier.height(16.dp))
        ScrambleText(
            stringResource(R.string.network_intro),
            color = muted,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(16.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                ScrambleText(
                    stringResource(R.string.network_auto_mode),
                    fontWeight = FontWeight.Bold,
                    color = onBg,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(4.dp))
                ScrambleText(
                    stringResource(R.string.network_auto_hint),
                    color = muted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            Switch(
                checked = profile.networkAutoMode,
                onCheckedChange = { vm.setNetworkAutoMode(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AccentViolet,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = if (isDark) Color(0xFF4B5563) else Color(0xFFD1D5DB)
                )
            )
        }

        Spacer(Modifier.height(12.dp))
        ScrambleText(
            stringResource(R.string.network_boost_options_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = onBg
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = card,
            border = BorderStroke(1.dp, btnBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp)) {
                BoostCheckRow(
                    label = stringResource(R.string.network_opt_carrier),
                    checked = profile.networkBoostOptions.contains(NetworkBoostOption.CARRIER_INFO),
                    onToggle = { vm.toggleNetworkBoostOption(NetworkBoostOption.CARRIER_INFO) },
                    onBg = onBg
                )
                BoostCheckRow(
                    label = stringResource(R.string.network_opt_scan_wifi),
                    checked = profile.networkBoostOptions.contains(NetworkBoostOption.SCAN_WIFI),
                    onToggle = { vm.toggleNetworkBoostOption(NetworkBoostOption.SCAN_WIFI) },
                    onBg = onBg
                )
                BoostCheckRow(
                    label = stringResource(R.string.network_opt_wifi_panel),
                    checked = profile.networkBoostOptions.contains(NetworkBoostOption.WIFI_PANEL),
                    onToggle = { vm.toggleNetworkBoostOption(NetworkBoostOption.WIFI_PANEL) },
                    onBg = onBg
                )
                BoostCheckRow(
                    label = stringResource(R.string.network_opt_battery),
                    checked = profile.networkBoostOptions.contains(NetworkBoostOption.BATTERY),
                    onToggle = { vm.toggleNetworkBoostOption(NetworkBoostOption.BATTERY) },
                    onBg = onBg
                )
                BoostCheckRow(
                    label = stringResource(R.string.network_opt_mobile),
                    checked = profile.networkBoostOptions.contains(NetworkBoostOption.MOBILE_DATA),
                    onToggle = { vm.toggleNetworkBoostOption(NetworkBoostOption.MOBILE_DATA) },
                    onBg = onBg
                )
                BoostCheckRow(
                    label = stringResource(R.string.network_opt_notif),
                    checked = profile.networkBoostOptions.contains(NetworkBoostOption.NOTIFICATIONS),
                    onToggle = { vm.toggleNetworkBoostOption(NetworkBoostOption.NOTIFICATIONS) },
                    onBg = onBg
                )
                BoostCheckRow(
                    label = stringResource(R.string.network_opt_game),
                    checked = profile.networkBoostOptions.contains(NetworkBoostOption.GAME_SETTINGS),
                    onToggle = { vm.toggleNetworkBoostOption(NetworkBoostOption.GAME_SETTINGS) },
                    onBg = onBg
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onApply() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentViolet,
                contentColor = Color.White
            )
        ) {
            ScrambleText(
                stringResource(R.string.network_apply),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        ScrambleText(
            stringResource(R.string.network_game_app),
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = onBg
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = card,
            border = BorderStroke(1.dp, btnBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showGamePicker = true }
        ) {
            Row(
                Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val pkg = profile.networkGamePackage
                val label = if (pkg != null) {
                    installed.find { it.packageName == pkg }?.label ?: pkg
                } else {
                    stringResource(R.string.network_pick_game)
                }
                if (pkg != null) {
                    AppPackageIcon(packageName = pkg, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                }
                Column(Modifier.weight(1f)) {
                    ScrambleText(
                        label,
                        fontWeight = FontWeight.SemiBold,
                        color = onBg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (pkg != null) {
                        ScrambleText(pkg, fontSize = 11.sp, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                ScrambleText(stringResource(R.string.network_change_game), color = AccentViolet, fontSize = 13.sp)
            }
        }
        profile.networkGamePackage?.let { pkg ->
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = { SystemActions.openAppDetailsSettings(ctx, pkg) },
                modifier = Modifier.fillMaxWidth()
            ) {
                ScrambleText(stringResource(R.string.network_open_game_settings))
            }
        }

        if (carrierLabel.isNotBlank() || scanResults.isNotEmpty() || wifiScanRan) {
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = if (isDark) Color(0xFF333333) else Color(0xFFE5E7EB))
            Spacer(Modifier.height(16.dp))
            if (carrierLabel.isNotBlank()) {
                ScrambleText(
                    stringResource(R.string.network_carrier),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = muted,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(6.dp))
                ScrambleText(carrierLabel, color = onBg, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(Modifier.height(14.dp))
            }
            if (scanResults.isNotEmpty() || wifiScanRan) {
                ScrambleText(
                    stringResource(R.string.network_ap_list),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = muted,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(8.dp))
                if (scanResults.isNotEmpty()) {
                    scanResults.take(24).forEach { ap ->
                        ApRow(ap = ap, onBg = onBg, muted = muted, card = card)
                        Spacer(Modifier.height(6.dp))
                    }
                } else {
                    ScrambleText(
                        stringResource(R.string.network_no_ap),
                        color = muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = if (isDark) Color(0xFF333333) else Color(0xFFE5E7EB))
        Spacer(Modifier.height(16.dp))
        NetworkQuickButton(
            label = stringResource(R.string.net_wifi_panel),
            onClick = { SystemActions.openWifiPanel(ctx) },
            btnBg = btnBg,
            border = btnBorder,
            onBg = onBg
        )
        Spacer(Modifier.height(8.dp))
        NetworkQuickButton(
            label = stringResource(R.string.net_mobile_data),
            onClick = { SystemActions.openMobileDataSettings(ctx) },
            btnBg = btnBg,
            border = btnBorder,
            onBg = onBg
        )
        Spacer(Modifier.height(8.dp))
        NetworkQuickButton(
            label = stringResource(R.string.net_battery),
            onClick = { SystemActions.requestIgnoreBatteryOptimizations(ctx) },
            btnBg = btnBg,
            border = btnBorder,
            onBg = onBg
        )
        Spacer(Modifier.height(8.dp))
        NetworkQuickButton(
            label = stringResource(R.string.net_notifications),
            onClick = { SystemActions.openAppNotificationSettings(ctx) },
            btnBg = btnBg,
            border = btnBorder,
            onBg = onBg
        )
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = if (isDark) Color(0xFF333333) else Color(0xFFE5E7EB))
        Spacer(Modifier.height(16.dp))
        NetworkSectionTitle(stringResource(R.string.network_wifi_title), onBg)
        Spacer(Modifier.height(8.dp))
        BodyParagraph(stringResource(R.string.network_wifi_body), muted)
        Spacer(Modifier.height(18.dp))
        NetworkSectionTitle(stringResource(R.string.network_mobile_title), onBg)
        Spacer(Modifier.height(8.dp))
        BodyParagraph(stringResource(R.string.network_mobile_body), muted)
        Spacer(Modifier.height(18.dp))
        NetworkSectionTitle(stringResource(R.string.network_power_title), onBg)
        Spacer(Modifier.height(8.dp))
        BodyParagraph(stringResource(R.string.network_power_body), muted)
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = card,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            ScrambleText(
                stringResource(R.string.net_dialog_help),
                color = muted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
    }

    if (showGamePicker) {
        Dialog(
            onDismissRequest = { showGamePicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showGamePicker = false }
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp, 24.dp, 0.dp, 0.dp),
                    color = card,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScrambleText(
                                stringResource(R.string.network_pick_game),
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = onBg
                            )
                            TextButton(onClick = { showGamePicker = false }) {
                                ScrambleText(stringResource(R.string.cancel))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(Modifier.heightIn(max = 400.dp)) {
                            items(installed, key = { it.packageName }) { app ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            vm.setNetworkGamePackage(app.packageName)
                                            showGamePicker = false
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppPackageIcon(packageName = app.packageName, size = 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        ScrambleText(
                                            app.label,
                                            fontWeight = FontWeight.SemiBold,
                                            color = onBg,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        ScrambleText(
                                            app.packageName,
                                            fontSize = 11.sp,
                                            color = muted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun runNetworkApply(
    ctx: android.content.Context,
    snack: SnackbarHostState,
    options: Set<String>,
    gamePackage: String?,
    onResult: (String, List<WifiApInfo>) -> Unit
) {
    val carrier = if (NetworkBoostOption.CARRIER_INFO in options) {
        NetworkBoostHelper.carrierName(ctx)
    } else ""
    if (NetworkBoostOption.SCAN_WIFI in options) {
        delay(500)
    }
    val aps = if (NetworkBoostOption.SCAN_WIFI in options) {
        NetworkBoostHelper.scanAccessPoints(ctx)
    } else emptyList()
    if (NetworkBoostOption.CARRIER_INFO in options || NetworkBoostOption.SCAN_WIFI in options) {
        onResult(carrier, aps)
    }
    if (NetworkBoostOption.BATTERY in options) {
        SystemActions.requestIgnoreBatteryOptimizations(ctx)
    }
    if (NetworkBoostOption.WIFI_PANEL in options) {
        SystemActions.openWifiPanel(ctx)
    }
    if (NetworkBoostOption.MOBILE_DATA in options) {
        SystemActions.openMobileDataSettings(ctx)
    }
    if (NetworkBoostOption.NOTIFICATIONS in options) {
        SystemActions.openAppNotificationSettings(ctx)
    }
    if (NetworkBoostOption.GAME_SETTINGS in options && gamePackage != null) {
        SystemActions.openAppDetailsSettings(ctx, gamePackage)
    }
    snack.showSnackbar(ctx.getString(R.string.network_apply_done))
}

@Composable
private fun BoostCheckRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    onBg: Color
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() }
        )
        ScrambleText(
            label,
            color = onBg,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f),
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun AppPackageIcon(packageName: String, size: androidx.compose.ui.unit.Dp) {
    val ctx = LocalContext.current
    val drawable = remember(packageName) {
        runCatching { ctx.packageManager.getApplicationIcon(packageName) }.getOrNull()
    }
    if (drawable != null) {
        AsyncImage(
            model = drawable,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            Modifier
                .size(size)
                .background(Color(0xFF4B5563), RoundedCornerShape(12.dp))
        )
    }
}

@Composable
private fun ApRow(ap: WifiApInfo, onBg: Color, muted: Color, card: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = card,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                ScrambleText(ap.ssid, fontWeight = FontWeight.SemiBold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                ScrambleText(
                    stringResource(R.string.network_ap_meta, ap.levelDbm, ap.frequencyMhz),
                    fontSize = 11.sp,
                    color = muted
                )
            }
        }
    }
}

@Composable
private fun NetworkSectionTitle(text: String, onBg: Color) {
    ScrambleText(text, fontSize = 16.sp, fontWeight = FontWeight.Black, color = onBg)
}

@Composable
private fun BodyParagraph(text: String, muted: Color) {
    ScrambleText(text, color = muted, fontSize = 13.sp, lineHeight = 19.sp)
}

@Composable
private fun NetworkQuickButton(
    label: String,
    onClick: () -> Unit,
    btnBg: Color,
    border: Color,
    onBg: Color
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = btnBg,
            contentColor = onBg
        )
    ) {
        ScrambleText(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
    }
}
