package com.biasense.app.ui

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.BatteryManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.biasense.app.data.InstalledApp
import com.biasense.app.data.InstalledAppsRepository
import com.biasense.app.data.Profile
import com.biasense.app.data.ProfileStore
import com.biasense.app.network.NetworkBoostOption
import com.biasense.app.display.DisplayRefreshRates
import com.biasense.app.service.OptimizationService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val store = ProfileStore(application)
    private val appsRepo = InstalledAppsRepository(application)

    val profile: StateFlow<Profile> = store.profile.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        Profile(
            "",
            null,
            false,
            "light",
            "120",
            0.66f,
            emptySet(),
            "system",
            0f,
            0f,
            false,
            false,
            null,
            NetworkBoostOption.defaults,
            null,
            null
        )
    )

    private val _availableFpsTiers = MutableStateFlow(setOf(60, 90, 120))
    val availableFpsTiers: StateFlow<Set<Int>> = _availableFpsTiers.asStateFlow()

    private val _fps = MutableStateFlow(118f)
    val fps: StateFlow<Float> = _fps.asStateFlow()
    private val _ping = MutableStateFlow(24)
    val ping: StateFlow<Int> = _ping.asStateFlow()
    private val _cpuLoad = MutableStateFlow(32)
    val cpuLoad: StateFlow<Int> = _cpuLoad.asStateFlow()
    private val _temp = MutableStateFlow(38.0)
    val temp: StateFlow<Double> = _temp.asStateFlow()
    private val _battery = MutableStateFlow(85)
    val battery: StateFlow<Int> = _battery.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _optimizationRunning = MutableStateFlow(false)
    val optimizationRunning: StateFlow<Boolean> = _optimizationRunning.asStateFlow()

    init {
        viewModelScope.launch {
            val tiers = DisplayRefreshRates.supportedFpsTiers(application)
            _availableFpsTiers.value = tiers
            val profileSnap = store.profile.first()
            val sel = profileSnap.selectedFps.toIntOrNull() ?: 60
            if (sel !in tiers) {
                val fallback = tiers.sortedDescending().firstOrNull { it <= sel }
                    ?: tiers.minOrNull()
                    ?: 60
                store.setSelectedFps(fallback.toString())
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(2000)
                tickMetrics()
            }
        }
    }

    private fun tickMetrics() {
        val cap = _availableFpsTiers.value.maxOrNull()?.toFloat() ?: 122f
        val lo = (cap - 4f).coerceAtLeast(30f)
        _fps.update { (it + if (Random.nextBoolean()) 1f else -1f).coerceIn(lo, cap + 2f) }
        _ping.update {
            (it + if (Random.nextFloat() > 0.8f) 5 else -2).coerceIn(18, 45)
        }
        _cpuLoad.update {
            (it + if (Random.nextBoolean()) 2 else -2).coerceIn(10, 95)
        }
        _temp.update {
            (it + if (Random.nextFloat() > 0.7f) 0.2 else -0.1).coerceIn(35.0, 44.0)
        }
        val app = getApplication<Application>()
        _battery.value = readBatteryPercent(app)
    }

    private fun readBatteryPercent(context: Context): Int {
        val bm = context.getSystemService(BatteryManager::class.java) ?: return _battery.value
        val v = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return if (v in 0..100) v else _battery.value
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _installedApps.value = appsRepo.loadLaunchableApps()
        }
    }

    fun register(nickname: String, avatarUri: String?) {
        viewModelScope.launch {
            store.saveRegistration(nickname.trim(), avatarUri)
        }
    }

    fun setAvatarUri(uri: String?) {
        viewModelScope.launch {
            store.setAvatarUri(uri)
        }
    }

    fun setTheme(mode: String) {
        viewModelScope.launch {
            store.setTheme(mode)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            store.setLanguage(code)
        }
    }

    fun setSelectedFps(id: String) {
        viewModelScope.launch {
            store.setSelectedFps(id)
        }
    }

    fun setOptimizationIntensity(v: Float) {
        viewModelScope.launch {
            store.setOptimizationIntensity(v)
        }
    }

    fun setOptimizationPackages(pkgs: Set<String>) {
        viewModelScope.launch {
            store.setOptimizationPackages(pkgs)
        }
    }

    fun toggleOptimizationPackage(packageName: String) {
        viewModelScope.launch {
            val cur = profile.first().optimizationPackages
            val next = if (packageName in cur) cur - packageName else cur + packageName
            store.setOptimizationPackages(next)
        }
    }

    fun saveSensorCalibration(biasX: Float, biasY: Float) {
        viewModelScope.launch {
            store.saveSensorCalibration(biasX, biasY)
        }
    }

    fun setNetworkAutoMode(enabled: Boolean) {
        viewModelScope.launch {
            store.setNetworkAutoMode(enabled)
        }
    }

    fun setNetworkGamePackage(packageName: String?) {
        viewModelScope.launch {
            store.setNetworkGamePackage(packageName)
        }
    }

    fun toggleNetworkBoostOption(key: String) {
        viewModelScope.launch {
            val cur = profile.first().networkBoostOptions
            val next = if (key in cur) cur - key else cur + key
            store.setNetworkBoostOptions(next)
        }
    }

    fun importExternalConfigFromUri(uri: Uri) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader().use { it?.readText() }
                ?: return@launch
            runCatching {
                val j = org.json.JSONObject(text)
                j.optString("selectedFps").takeIf { it.isNotBlank() }?.let { store.setSelectedFps(it) }
                if (j.has("optimizationIntensity")) {
                    store.setOptimizationIntensity(j.optDouble("optimizationIntensity").toFloat().coerceIn(0f, 1f))
                }
                if (j.has("sensorBiasX") && j.has("sensorBiasY")) {
                    store.saveSensorCalibration(
                        j.optDouble("sensorBiasX").toFloat(),
                        j.optDouble("sensorBiasY").toFloat()
                    )
                }
                j.optString("language").takeIf { it.isNotBlank() }?.let { store.setLanguage(it) }
            }
            val name = runCatching {
                ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (i >= 0 && c.moveToFirst()) c.getString(i) else null
                }
            }.getOrNull()
            store.setExternalConfig(uri.toString(), name ?: uri.lastPathSegment)
        }
    }

    fun clearExternalConfig() {
        viewModelScope.launch {
            store.setExternalConfig(null, null)
        }
    }

    fun startOptimizationWithPackages(pkgs: Set<String>) {
        viewModelScope.launch {
            store.setOptimizationPackages(pkgs)
            OptimizationService.start(getApplication(), pkgs.toList())
            _optimizationRunning.value = true
        }
    }

    fun pauseOptimization() {
        OptimizationService.sendAction(getApplication(), OptimizationService.ACTION_PAUSE)
    }

    fun resumeOptimization() {
        OptimizationService.sendAction(getApplication(), OptimizationService.ACTION_RESUME)
    }

    fun stopOptimization() {
        OptimizationService.stop(getApplication())
        _optimizationRunning.value = false
    }

    fun syncOptimizationRunning() {
        val ctx = getApplication<Application>()
        val running = isServiceRunning(ctx, OptimizationService::class.java.name)
        _optimizationRunning.value = running
    }

    fun logout() {
        viewModelScope.launch {
            store.logout()
        }
    }

    fun deviceModel(): String = Build.MODEL.ifBlank { "Android" }

    fun deviceCpu(): String {
        val hw = Build.HARDWARE
        val abis = Build.SUPPORTED_ABIS?.firstOrNull().orEmpty()
        return listOf(abis, hw).filter { it.isNotBlank() }.joinToString(" · ")
    }

    fun deviceRamLabel(): String {
        val ctx = getApplication<Application>()
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val gb = mi.totalMem / (1024.0 * 1024.0 * 1024.0)
        return String.format(java.util.Locale.US, "%.0f GB", gb)
    }
}

@Suppress("DEPRECATION")
private fun isServiceRunning(context: Context, className: String): Boolean {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    for (s in am.getRunningServices(64)) {
        if (s.service.className == className) return true
    }
    return false
}
