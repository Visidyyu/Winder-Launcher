package com.biasense.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.util.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.biasense.app.R
import com.biasense.app.BuildConfig
import com.biasense.app.data.InstalledApp
import com.biasense.app.ui.icons.OuiIcon
import dev.oneuiproject.oneui.R as OuiR
import com.biasense.app.ui.AppViewModel
import com.biasense.app.ui.components.FloatingNotchNavBar
import com.biasense.app.ui.components.BiaLogo
import com.biasense.app.ui.components.GitHubIdenticon
import com.biasense.app.ui.theme.AccentViolet
import com.biasense.app.ui.theme.DarkBg
import com.biasense.app.ui.theme.LightBg
import com.biasense.app.system.SystemActions
import com.biasense.app.ui.text.ScrambleText
import com.biasense.app.ui.picker.OpenPersistableDocument
import kotlin.math.absoluteValue
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(vm: AppViewModel) {
    val profile by vm.profile.collectAsStateWithLifecycle()
    val fps by vm.fps.collectAsStateWithLifecycle()
    val ping by vm.ping.collectAsStateWithLifecycle()
    val cpu by vm.cpuLoad.collectAsStateWithLifecycle()
    val temp by vm.temp.collectAsStateWithLifecycle()
    val battery by vm.battery.collectAsStateWithLifecycle()
    val optRunning by vm.optimizationRunning.collectAsStateWithLifecycle()
    val installed by vm.installedApps.collectAsStateWithLifecycle()
    val availableFps by vm.availableFpsTiers.collectAsStateWithLifecycle()

    val isDark = when (profile.theme) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val bg = if (isDark) DarkBg else LightBg
    val onBg = if (isDark) Color.White else Color(0xFF111111)
    val muted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF9CA3AF)
    val card = if (isDark) Color(0xFF161B26) else Color.White
    val navSelected = if (isDark) Color.White else Color.Black
    val navUnselected = if (isDark) Color(0xFF71717A) else Color(0xFFA0A0A0)
    /** Полоса «Состояние устройства»: тёмный баннер, как иконка лаунчера (светлый текст на тёмном). */
    val deviceBannerBg = Color(0xFF020617)
    val deviceBannerMuted = Color(0xFF94A3B8)
    val deviceBannerIcon = Color(0xFFCBD5E1)
    val deviceBannerAccent = Color(0xFF64748B)
    val density = LocalDensity.current

    var showModal by remember { mutableStateOf<String?>(null) }
    var activeTab by rememberSaveable { mutableStateOf("home") }
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val pageOrder = remember {
        listOf("settings", "calibration", "home", "profile", "network")
    }
    val pagerState = rememberPagerState(
        initialPage = pageOrder.indexOf(activeTab).coerceIn(0, 4),
        pageCount = { 5 }
    )

    LaunchedEffect(activeTab) {
        val idx = pageOrder.indexOf(activeTab).coerceIn(0, 4)
        if (pagerState.currentPage != idx) {
            pagerState.animateScrollToPage(
                page = idx,
                animationSpec = tween(380, easing = FastOutSlowInEasing)
            )
        }
        if (activeTab == "settings" || activeTab == "network") vm.loadInstalledApps()
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                val next = pageOrder.getOrNull(page) ?: return@collect
                if (activeTab != next) activeTab = next
            }
    }

    val pickConfigLauncher = rememberLauncherForActivityResult(OpenPersistableDocument()) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            vm.importExternalConfigFromUri(uri)
            scope.launch { snack.showSnackbar(ctx.getString(R.string.settings_config_imported)) }
        }
    }

    LaunchedEffect(showModal) {
        if (showModal == "opt") vm.loadInstalledApps()
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) vm.syncOptimizationRunning()
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
        containerColor = bg,
        snackbarHost = {
            SnackbarHost(
                hostState = snack,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        },
        bottomBar = {
            FloatingNotchNavBar(
                activeTab = activeTab,
                onSelect = { activeTab = it },
                isDark = isDark,
                navSelected = navSelected,
                navUnselected = navUnselected
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(bg)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val tab = pageOrder[page]
                val pageOffset =
                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val o = pageOffset.absoluteValue.coerceIn(0f, 1f)
                            val progress = 1f - o
                            cameraDistance = 22f * density.density
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                            rotationY = pageOffset * -18f
                            val scl = lerp(0.86f, 1f, progress)
                            scaleX = scl
                            scaleY = scl
                            alpha = lerp(0.72f, 1f, progress)
                            translationX = pageOffset * size.width * 0.07f
                        }
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .statusBarsPadding()
                        .padding(top = 10.dp, bottom = 20.dp)
                ) {
                    when (tab) {
                    "home" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            ) {
                                ScrambleText(
                                    stringResource(R.string.profile_header),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = muted,
                                    letterSpacing = 2.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                ScrambleText(
                                    profile.nickname,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = onBg
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .shadow(4.dp, RoundedCornerShape(24.dp))
                                    .background(card, RoundedCornerShape(24.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profile.avatarUri != null) {
                                    AsyncImage(
                                        model = profile.avatarUri,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    GitHubIdenticon(seed = profile.nickname, size = 48.dp)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.Center
                            ) {
                                ScrambleText(
                                    stringResource(R.string.system_state),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = muted,
                                    letterSpacing = 2.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OuiIcon(OuiR.drawable.ic_oui_device, modifier = Modifier.size(18.dp), tint = muted)
                                        Spacer(Modifier.width(6.dp))
                                        ScrambleText("$cpu%", fontSize = 18.sp, fontWeight = FontWeight.Black, color = onBg)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        OuiIcon(
                                            OuiR.drawable.ic_oui_temperature,
                                            modifier = Modifier.size(18.dp),
                                            tint = muted
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        ScrambleText(
                                            "${"%.1f".format(temp)}°C",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = onBg
                                        )
                                    }
                                }
                            }
                            val pingIconBg =
                                if (isDark) AccentViolet.copy(alpha = 0.14f) else AccentViolet.copy(alpha = 0.10f)
                            val pingIconTint = AccentViolet
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = card,
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ScrambleText(
                                            stringResource(R.string.ping),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AccentViolet,
                                            letterSpacing = 1.sp
                                        )
                                        ScrambleText(
                                            "$ping ms",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AccentViolet
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(pingIconBg, RoundedCornerShape(50)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OuiIcon(OuiR.drawable.ic_oui_wifi, modifier = Modifier.size(13.dp), tint = pingIconTint)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickTile(OuiR.drawable.ic_oui_send, stringResource(R.string.optimization), card, onBg) { showModal = "opt" }
                            QuickTile(OuiR.drawable.ic_oui_wifi, stringResource(R.string.network), card, onBg) { activeTab = "network" }
                            QuickTile(OuiR.drawable.ic_oui_recent, stringResource(R.string.history), card, onBg) {
                                scope.launch { snack.showSnackbar(ctx.getString(R.string.history_soon)) }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 152.dp)
                                .background(deviceBannerBg, RoundedCornerShape(26.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(deviceBannerAccent)
                                    )
                                    ScrambleText(
                                        stringResource(R.string.device_status),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = deviceBannerMuted,
                                        letterSpacing = 1.6.sp
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    DeviceStatBlock(
                                        icon = OuiR.drawable.ic_oui_game,
                                        label = stringResource(R.string.fps),
                                        value = "${fps.toInt()}",
                                        labelColor = deviceBannerMuted,
                                        valueColor = Color.White,
                                        iconTint = deviceBannerIcon,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DeviceStatBlock(
                                        icon = OuiR.drawable.ic_oui_battery,
                                        label = stringResource(R.string.charge),
                                        value = "$battery%",
                                        labelColor = deviceBannerMuted,
                                        valueColor = Color.White,
                                        iconTint = deviceBannerIcon,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                DeviceStatBlock(
                                    icon = OuiR.drawable.ic_oui_apps,
                                    label = stringResource(R.string.version),
                                    value = stringResource(
                                        R.string.version_line,
                                        BuildConfig.VERSION_NAME,
                                        if (BuildConfig.DEBUG) ctx.getString(R.string.version_test_suffix) else ""
                                    ),
                                    labelColor = deviceBannerMuted,
                                    valueColor = Color.White,
                                    iconTint = deviceBannerIcon,
                                    modifier = Modifier.fillMaxWidth(),
                                    valueMaxLines = 2
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            BiaLogo(
                                modifier = Modifier
                                    .height(96.dp)
                                    .aspectRatio(1f),
                                tint = Color.White,
                                contentScale = ContentScale.Fit
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        HomeTab(vm, card, onBg, isDark)
                    }
                    "settings" -> {
                        ScrambleText(
                            stringResource(R.string.nav_settings),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = onBg,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(20.dp))
                        FpsSettingsTab(
                            vm = vm,
                            profile = profile,
                            availableFps = availableFps,
                            installed = installed,
                            card = card,
                            onBg = onBg,
                            muted = muted,
                            isDark = isDark,
                            onOpenOptimizationDialog = { showModal = "opt" },
                            onPickExternalConfig = { pickConfigLauncher.launch("*/*") },
                            onClearExternalConfig = { vm.clearExternalConfig() }
                        )
                    }
                    "calibration" -> {
                        CalibrationTab(
                            profile = profile,
                            vm = vm,
                            onBg = onBg,
                            muted = muted,
                            card = card,
                            onShowMessage = { msg -> scope.launch { snack.showSnackbar(msg) } }
                        )
                    }
                    "network" -> {
                        NetworkTab(
                            vm = vm,
                            profile = profile,
                            installed = installed,
                            card = card,
                            onBg = onBg,
                            muted = muted,
                            isDark = isDark,
                            snack = snack,
                            scope = scope
                        )
                    }
                    "profile" -> {
                        ScrambleText(
                            stringResource(R.string.nav_profile),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = onBg,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))
                        ProfileTab(
                            profile = profile,
                            card = card,
                            onBg = onBg,
                            muted = muted,
                            isDark = isDark,
                            onTheme = { mode ->
                                if (mode == "dark") {
                                    scope.launch { snack.showSnackbar(ctx.getString(R.string.theme_dark_in_development)) }
                                } else {
                                    vm.setTheme(mode)
                                }
                            },
                            onLanguage = { vm.setLanguage(it) },
                            onAccount = { scope.launch { snack.showSnackbar(ctx.getString(R.string.account_soon)) } },
                            onInviteFriends = {
                                scope.launch { snack.showSnackbar(ctx.getString(R.string.profile_invite_soon)) }
                            },
                            onDeveloperLink = {
                                try {
                                    ctx.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(ctx.getString(R.string.developer_github_url)))
                                    )
                                } catch (_: Exception) {
                                }
                            },
                            onLogout = { vm.logout() }
                        )
                    }
                }
            }
        }
        }
    }

    if (showModal == "opt") {
        OptimizationDialog(
            profile = profile,
            installed = installed,
            optRunning = optRunning,
            onDismiss = { showModal = null },
            onStart = { selected ->
                vm.startOptimizationWithPackages(selected)
            },
            onPause = { vm.pauseOptimization() },
            onResume = { vm.resumeOptimization() },
            onStop = {
                vm.stopOptimization()
                showModal = null
            },
            onIntensityChange = { vm.setOptimizationIntensity(it) }
        )
    }
    if (showModal == "net") {
        NetworkDialog(
            onDismiss = { showModal = null },
            onWifi = { SystemActions.openWifiPanel(ctx) },
            onMobile = { SystemActions.openMobileDataSettings(ctx) },
            onBattery = { SystemActions.requestIgnoreBatteryOptimizations(ctx) },
            onNotif = { SystemActions.openAppNotificationSettings(ctx) },
            autoOpenWifiOnShow = true
        )
    }
}

@Composable
private fun DeviceStatBlock(
    icon: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    labelColor: Color = Color(0xFF94A3B8),
    valueColor: Color = Color.White,
    iconTint: Color = Color(0xFFCBD5E1),
    valueMaxLines: Int = 1
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            OuiIcon(icon, modifier = Modifier.size(17.dp), tint = iconTint)
        }
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            ScrambleText(
                label,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 10.sp
            )
            ScrambleText(
                value,
                fontSize = if (valueMaxLines > 1) 12.sp else 13.sp,
                fontWeight = FontWeight.Black,
                color = valueColor,
                maxLines = valueMaxLines,
                overflow = TextOverflow.Ellipsis,
                lineHeight = if (valueMaxLines > 1) 15.sp else 14.sp
            )
        }
    }
}

@Composable
private fun RowScope.QuickTile(
    iconRes: Int,
    label: String,
    card: Color,
    onBg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .height(82.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = card,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                OuiIcon(iconRes, modifier = Modifier.size(22.dp), tint = onBg)
            }
            Spacer(Modifier.height(6.dp))
            ScrambleText(
                text = label,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Black,
                color = onBg,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HomeTab(vm: AppViewModel, card: Color, onBg: Color, isDark: Boolean) {
    Column {
        ScrambleText(
            stringResource(R.string.tab_device),
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = onBg,
        )
        Spacer(Modifier.height(12.dp))
        DeviceRow(OuiR.drawable.ic_oui_phone, stringResource(R.string.device_model), vm.deviceModel(), card, onBg, isDark)
        Spacer(Modifier.height(10.dp))
        DeviceRow(OuiR.drawable.ic_oui_device, stringResource(R.string.device_cpu), vm.deviceCpu(), card, onBg, isDark)
        Spacer(Modifier.height(10.dp))
        DeviceRow(OuiR.drawable.ic_oui_manage_storage, stringResource(R.string.device_ram), vm.deviceRamLabel(), card, onBg, isDark)
    }
}

@Composable
private fun DeviceRow(
    iconRes: Int,
    label: String,
    value: String,
    card: Color,
    onBg: Color,
    isDark: Boolean
) {
    val iconBg = if (isDark) Color(0xFF2A3142) else Color(0xFFF3F4F6)
    val iconTint = if (isDark) Color(0xFFE5E7EB) else Color(0xFF111111)
    Surface(shape = RoundedCornerShape(22.dp), color = card, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                OuiIcon(iconRes, modifier = Modifier.size(21.dp), tint = iconTint)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                ScrambleText(
                    label.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF9CA3AF),
                    letterSpacing = 0.4.sp
                )
                Spacer(Modifier.height(4.dp))
                ScrambleText(
                    value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = onBg,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FpsSettingsTab(
    vm: AppViewModel,
    profile: com.biasense.app.data.Profile,
    availableFps: Set<Int>,
    installed: List<InstalledApp>,
    card: Color,
    onBg: Color,
    muted: Color,
    isDark: Boolean,
    onOpenOptimizationDialog: () -> Unit,
    onPickExternalConfig: () -> Unit,
    onClearExternalConfig: () -> Unit
) {
    val chipBg = if (isDark) Color(0xFF1F2430) else Color(0xFFF9FAFB)
    val presets = listOf(
        Triple("120", R.string.fps_120, R.string.fps_120_desc) to Triple("5.86", "0", "0.65"),
        Triple("90", R.string.fps_90, R.string.fps_90_desc) to Triple("7.03", "Def", "0"),
        Triple("60", R.string.fps_60, R.string.fps_60_desc) to Triple("5.01", "0", "0")
    ).filter { (head, _) -> head.first.toInt() in availableFps }
    val configCardBorder = if (isDark) Color(0xFF3D4556) else Color(0xFFE5E7EB)
    Column {
        ScrambleText(
            stringResource(R.string.settings_config_dll_title),
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = onBg
        )
        Spacer(Modifier.height(8.dp))
        ScrambleText(
            stringResource(R.string.settings_config_dll_desc),
            fontSize = 12.sp,
            color = muted,
            lineHeight = 17.sp
        )
        Spacer(Modifier.height(24.dp))
        val bannerOverlap = 118.dp
        val bannerHeight = 276.dp
        val innerTopPad = bannerHeight - bannerOverlap + 12.dp
        Box(Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = card,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, configCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = bannerOverlap)
                    .zIndex(0f)
            ) {
                Column(
                    modifier = Modifier.padding(
                        top = innerTopPad,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 18.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ScrambleText(
                        profile.externalConfigName ?: stringResource(R.string.settings_config_none),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = onBg,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AccentViolet)
                                .clickable { onPickExternalConfig() }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ScrambleText(
                                stringResource(R.string.settings_config_import),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onClearExternalConfig,
                            enabled = profile.externalConfigUri != null,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            ScrambleText(stringResource(R.string.settings_config_clear))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    ScrambleText(
                        stringResource(R.string.settings_config_json_hint),
                        fontSize = 11.sp,
                        color = muted,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Image(
                painter = painterResource(R.drawable.ic_config_banner_folder),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .height(bannerHeight)
                    .fillMaxWidth(0.92f)
                    .zIndex(1f),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(Modifier.height(20.dp))
        ScrambleText(
            stringResource(R.string.fps_config),
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = onBg,
        )
        Spacer(Modifier.height(10.dp))
        presets.forEach { (head, vals) ->
            val (id, titleRes, descRes) = head
            val title = stringResource(titleRes)
            val desc = stringResource(descRes)
            val selected = profile.selectedFps == id
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (selected) Color.Black else card,
                shadowElevation = if (selected) 0.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { vm.setSelectedFps(id) }
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            ScrambleText(title, fontSize = 18.sp, fontWeight = FontWeight.Black, color = if (selected) Color.White else onBg)
                            ScrambleText(
                                desc,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color(0xFF9CA3AF) else Color(0xFFD1D5DB)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .border(1.dp, if (selected) Color.White.copy(alpha = 0.35f) else Color(0xFFE5E7EB), RoundedCornerShape(22.dp))
                                .background(
                                    if (selected) Color.White.copy(alpha = 0.12f) else Color(0xFFF3F4F6),
                                    RoundedCornerShape(22.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            OuiIcon(OuiR.drawable.ic_oui_lightning, modifier = Modifier.size(26.dp), tint = if (selected) Color.White else Color(0xFF64748B))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FpsChip(stringResource(R.string.fps_chip_sens), vals.first, selected, muted, chipBg)
                        FpsChip(stringResource(R.string.fps_chip_accel), vals.second, selected, muted, chipBg)
                        FpsChip(stringResource(R.string.fps_chip_smooth), vals.third, selected, muted, chipBg)
                    }
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = card,
            shadowElevation = 1.dp,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OuiIcon(
                        OuiR.drawable.ic_oui_motion,
                        modifier = Modifier.size(22.dp),
                        tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                    )
                    ScrambleText(stringResource(R.string.gyro), fontWeight = FontWeight.Black, fontSize = 17.sp, color = onBg)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GyroCell(stringResource(R.string.gyro_sens), "0.98", onBg, muted, isDark)
                    GyroCell(stringResource(R.string.gyro_inv), stringResource(R.string.gyro_on), onBg, muted, isDark)
                }
            }
        }
        ScrambleText(
            stringResource(R.string.settings_opt_apps_title),
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = onBg
        )
        Spacer(Modifier.height(6.dp))
        ScrambleText(
            stringResource(R.string.settings_opt_apps_desc),
            fontSize = 12.sp,
            color = muted,
            lineHeight = 17.sp
        )
        Spacer(Modifier.height(12.dp))
        Surface(shape = RoundedCornerShape(20.dp), color = card, shadowElevation = 1.dp) {
            if (installed.isEmpty()) {
                ScrambleText(
                    stringResource(R.string.opt_apps_header),
                    modifier = Modifier.padding(20.dp),
                    color = muted,
                    fontSize = 13.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    items(installed, key = { it.packageName }) { app ->
                        val checked = profile.optimizationPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.toggleOptimizationPackage(app.packageName) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { vm.toggleOptimizationPackage(app.packageName) }
                            )
                            Column(Modifier.weight(1f)) {
                                ScrambleText(app.label, fontWeight = FontWeight.Bold, color = onBg, fontSize = 14.sp)
                                ScrambleText(
                                    app.packageName,
                                    fontSize = 10.sp,
                                    color = muted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        HorizontalDivider(color = if (isDark) Color(0xFF2D3548) else Color(0xFFF3F4F6))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AccentViolet)
                .clickable { onOpenOptimizationDialog() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            ScrambleText(
                stringResource(R.string.settings_opt_open_dialog),
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RowScope.FpsChip(label: String, value: String, selected: Boolean, muted: Color, chipBg: Color) {
    Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0x14FFFFFF) else chipBg
    ) {
        Column(
            Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScrambleText(
                label.uppercase(),
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
                color = if (selected) Color(0xFF9CA3AF) else muted
            )
            ScrambleText(value, fontWeight = FontWeight.Black, color = if (selected) Color.White else Color(0xFF111111))
        }
    }
}

@Composable
private fun RowScope.GyroCell(title: String, value: String, onBg: Color, muted: Color, isDark: Boolean) {
    Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF252838) else Color(0xFFF9FAFB)
    ) {
        Column(Modifier.padding(16.dp)) {
            ScrambleText(title.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Black, color = muted)
            ScrambleText(value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = onBg)
        }
    }
}

@Composable
private fun ProfileSectionTitle(text: String, muted: Color) {
    ScrambleText(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Black,
        color = muted,
        letterSpacing = 2.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun ProfileInviteBanner(isDark: Boolean, onClick: () -> Unit) {
    val brush = if (isDark) {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF0A0A0A), Color(0xFF1F1F1F), Color(0xFF141414))
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF5F5F5), Color(0xFFE8E8E8))
        )
    }
    val titleColor = if (isDark) Color.White else Color(0xFF111111)
    val subColor = if (isDark) Color(0xFF9CA3AF) else Color(0xFF525252)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(108.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(brush)
            .border(1.dp, if (isDark) Color(0xFF3F3F3F) else Color(0xFFD4D4D4), RoundedCornerShape(28.dp))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF2A2A2A) else Color(0xFFEDEDED)),
                contentAlignment = Alignment.Center
            ) {
                OuiIcon(
                    OuiR.drawable.ic_oui_contact,
                    modifier = Modifier.size(24.dp),
                    tint = if (isDark) Color.White else Color.Black
                )
            }
            Column {
                ScrambleText(
                    stringResource(R.string.profile_invite_title),
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = titleColor
                )
                Spacer(Modifier.height(2.dp))
                ScrambleText(
                    stringResource(R.string.profile_invite_subtitle),
                    fontSize = 11.sp,
                    color = subColor,
                    lineHeight = 14.sp
                )
            }
        }
        OuiIcon(
            OuiR.drawable.ic_oui_keyboard_arrow_right,
            modifier = Modifier.size(22.dp),
            tint = if (isDark) Color(0xFF9CA3AF) else Color(0xFF737373)
        )
    }
}

@Composable
private fun ProfileTab(
    profile: com.biasense.app.data.Profile,
    card: Color,
    onBg: Color,
    muted: Color,
    isDark: Boolean,
    onTheme: (String) -> Unit,
    onLanguage: (String) -> Unit,
    onAccount: () -> Unit,
    onInviteFriends: () -> Unit,
    onDeveloperLink: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogout by remember { mutableStateOf(false) }
    val avatarRing = if (isDark) Color(0xFF374151) else Color.White
    val menuIconBg = if (isDark) Color(0xFF252B38) else Color(0xFFF3F4F6)
    val dividerColor = if (isDark) Color(0xFF2D3548) else Color(0xFFF3F4F6)
    val chevronMuted = if (isDark) Color(0xFF6B7280) else Color(0xFFD1D5DB)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(108.dp)
                .border(3.dp, avatarRing, CircleShape)
                .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f), spotColor = Color.Black.copy(alpha = 0.18f))
                .clip(CircleShape)
                .background(card),
            contentAlignment = Alignment.Center
        ) {
            if (profile.avatarUri != null) {
                AsyncImage(
                    model = profile.avatarUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                GitHubIdenticon(seed = profile.nickname, size = 108.dp)
            }
        }
        Spacer(Modifier.height(18.dp))
        ScrambleText(profile.nickname, fontSize = 24.sp, fontWeight = FontWeight.Black, color = onBg)
        Spacer(Modifier.height(4.dp))
        ScrambleText(
            stringResource(R.string.tagline),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = card,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onDeveloperLink() }
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(menuIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        OuiIcon(
                            OuiR.drawable.ic_oui_internet_website,
                            modifier = Modifier.size(22.dp),
                            tint = onBg
                        )
                    }
                    Column {
                        ScrambleText(
                            stringResource(R.string.profile_developer_title),
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = onBg
                        )
                        Spacer(Modifier.height(2.dp))
                        ScrambleText(
                            stringResource(R.string.profile_developer_subtitle),
                            fontSize = 12.sp,
                            color = AccentViolet,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OuiIcon(
                    OuiR.drawable.ic_oui_keyboard_arrow_right,
                    modifier = Modifier.size(22.dp),
                    tint = chevronMuted
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        ProfileInviteBanner(isDark = isDark, onClick = onInviteFriends)
        Spacer(Modifier.height(24.dp))
        ProfileSectionTitle(stringResource(R.string.language_settings), muted)
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = card,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LangChip(stringResource(R.string.lang_system), profile.language == "system") { onLanguage("system") }
                LangChip("EN", profile.language == "en") { onLanguage("en") }
                LangChip("RU", profile.language == "ru") { onLanguage("ru") }
                LangChip("JA", profile.language == "ja") { onLanguage("ja") }
            }
        }
        Spacer(Modifier.height(18.dp))
        ProfileSectionTitle(stringResource(R.string.theme_settings), muted)
        Spacer(Modifier.height(10.dp))
        Surface(shape = RoundedCornerShape(28.dp), color = card, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(10.dp)) {
                ThemeBtn(OuiR.drawable.ic_oui_brightness, stringResource(R.string.theme_light), profile.theme == "light") { onTheme("light") }
                ThemeBtn(OuiR.drawable.ic_oui_dark, stringResource(R.string.theme_dark), profile.theme == "dark") { onTheme("dark") }
                ThemeBtn(OuiR.drawable.ic_oui_auto_sync, stringResource(R.string.theme_system), profile.theme == "system") { onTheme("system") }
            }
        }
        Spacer(Modifier.height(18.dp))
        Surface(shape = RoundedCornerShape(28.dp), color = card, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAccount() }
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(menuIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            OuiIcon(OuiR.drawable.ic_oui_settings, modifier = Modifier.size(22.dp), tint = onBg)
                        }
                        ScrambleText(stringResource(R.string.account_params), fontWeight = FontWeight.Black, fontSize = 15.sp, color = onBg)
                    }
                    OuiIcon(OuiR.drawable.ic_oui_keyboard_arrow_right, modifier = Modifier.size(22.dp), tint = chevronMuted)
                }
                HorizontalDivider(color = dividerColor, modifier = Modifier.padding(horizontal = 18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLogout = true }
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x14EF4444)),
                        contentAlignment = Alignment.Center
                    ) {
                        OuiIcon(OuiR.drawable.ic_oui_leave, modifier = Modifier.size(22.dp), tint = Color(0xFFEF4444))
                    }
                    ScrambleText(stringResource(R.string.logout), fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFFEF4444))
                }
            }
        }
    }
    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            confirmButton = {
                TextButton(onClick = {
                    showLogout = false
                    onLogout()
                }) { ScrambleText(stringResource(R.string.logout)) }
            },
            dismissButton = {
                TextButton(onClick = { showLogout = false }) { ScrambleText(stringResource(R.string.cancel)) }
            },
            title = { ScrambleText(stringResource(R.string.logout_confirm_title)) },
            text = { ScrambleText(stringResource(R.string.logout_confirm_body)) }
        )
    }
}

@Composable
private fun RowScope.LangChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AccentViolet else Color(0xFFF9FAFB)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            ScrambleText(
                label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = if (selected) Color.White else Color(0xFF6B7280)
            )
        }
    }
}

@Composable
private fun RowScope.ThemeBtn(
    iconRes: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (selected) AccentViolet else Color.Transparent
    ) {
        Row(
            Modifier.padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OuiIcon(iconRes, modifier = Modifier.size(18.dp), tint = if (selected) Color.White else Color(0xFFD1D5DB))
            Spacer(Modifier.width(6.dp))
            ScrambleText(
                label.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = if (selected) Color.White else Color(0xFFD1D5DB)
            )
        }
    }
}

@Composable
private fun OptimizationDialog(
    profile: com.biasense.app.data.Profile,
    installed: List<com.biasense.app.data.InstalledApp>,
    optRunning: Boolean,
    onDismiss: () -> Unit,
    onStart: (Set<String>) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onIntensityChange: (Float) -> Unit
) {
    var selected by remember(profile.optimizationPackages) { mutableStateOf(profile.optimizationPackages) }
    var localPaused by remember { mutableStateOf(false) }
    var intensity by remember(profile.optimizationIntensity) { mutableFloatStateOf(profile.optimizationIntensity) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(40.dp),
                color = Color.White
            ) {
                Column(Modifier.padding(32.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        ScrambleText(stringResource(R.string.opt_dialog_title), fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFF3F4F6), RoundedCornerShape(50))
                                .clickable { onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            ScrambleText("✕", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OptBtn(OuiR.drawable.ic_oui_control_play, stringResource(R.string.opt_start)) {
                            localPaused = false
                            onStart(selected)
                        }
                        OptBtn(
                            if (localPaused) OuiR.drawable.ic_oui_control_play else OuiR.drawable.ic_oui_control_pause,
                            if (localPaused) stringResource(R.string.opt_resume) else stringResource(R.string.opt_pause)
                        ) {
                            if (localPaused) {
                                localPaused = false
                                onResume()
                            } else {
                                localPaused = true
                                onPause()
                            }
                        }
                        OptBtn(OuiR.drawable.ic_oui_control_stop, stringResource(R.string.opt_stop)) {
                            localPaused = false
                            onStop()
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        ScrambleText(stringResource(R.string.opt_mini), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9CA3AF), letterSpacing = 2.sp)
                        OuiIcon(OuiR.drawable.ic_oui_settings, modifier = Modifier.size(16.dp), tint = Color(0xFF9CA3AF))
                    }
                    Spacer(Modifier.height(8.dp))
                    ScrambleText(stringResource(R.string.opt_intensity), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                    Slider(
                        value = intensity,
                        onValueChange = {
                            intensity = it
                            onIntensityChange(it)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = AccentViolet,
                            activeTrackColor = AccentViolet,
                            inactiveTrackColor = Color(0xFFE5E7EB)
                        )
                    )
                    Spacer(Modifier.height(16.dp))
                    ScrambleText(stringResource(R.string.opt_apps_header), fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF9CA3AF))
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(Modifier.heightIn(max = 220.dp)) {
                        items(installed, key = { it.packageName }) { app ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selected = if (selected.contains(app.packageName)) selected - app.packageName
                                        else selected + app.packageName
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    ScrambleText(app.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    ScrambleText(app.packageName, fontSize = 10.sp, color = Color(0xFF9CA3AF))
                                }
                                Checkbox(checked = selected.contains(app.packageName), onCheckedChange = {
                                    selected = if (it) selected + app.packageName else selected - app.packageName
                                })
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    ScrambleText(
                        if (optRunning && !localPaused) stringResource(R.string.opt_status_active) else if (localPaused) stringResource(R.string.opt_status_paused) else stringResource(R.string.opt_status_stopped),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.OptBtn(
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFF9FAFB)
    ) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OuiIcon(iconRes, modifier = Modifier.size(24.dp), tint = AccentViolet)
            ScrambleText(label.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Black, color = AccentViolet)
        }
    }
}

@Composable
private fun NetworkDialog(
    onDismiss: () -> Unit,
    onWifi: () -> Unit,
    onMobile: () -> Unit,
    onBattery: () -> Unit,
    onNotif: () -> Unit,
    autoOpenWifiOnShow: Boolean = false
) {
    LaunchedEffect(Unit) {
        if (autoOpenWifiOnShow) onWifi()
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(40.dp),
                color = Color.White
            ) {
                Column(Modifier.padding(32.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        ScrambleText(stringResource(R.string.net_dialog_title), fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFF3F4F6), RoundedCornerShape(50))
                                .clickable { onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            ScrambleText("✕", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    ScrambleText(
                        stringResource(R.string.net_dialog_help),
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                    Spacer(Modifier.height(16.dp))
                    NetBtn(stringResource(R.string.net_wifi_panel), onWifi)
                    Spacer(Modifier.height(8.dp))
                    NetBtn(stringResource(R.string.net_mobile_data), onMobile)
                    Spacer(Modifier.height(8.dp))
                    NetBtn(stringResource(R.string.net_battery), onBattery)
                    Spacer(Modifier.height(8.dp))
                    NetBtn(stringResource(R.string.net_notifications), onNotif)
                }
            }
        }
    }
}

@Composable
private fun NetBtn(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = AccentViolet
    ) {
        ScrambleText(
            label,
            modifier = Modifier.padding(16.dp),
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp
        )
    }
}
