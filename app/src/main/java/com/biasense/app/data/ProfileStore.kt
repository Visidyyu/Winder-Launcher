package com.biasense.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.biasense.app.network.NetworkBoostOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "bia_profile")

class ProfileStore(private val context: Context) {

    private object Keys {
        val nickname = stringPreferencesKey("nickname")
        val avatarUri = stringPreferencesKey("avatar_uri")
        val registered = booleanPreferencesKey("registered")
        val theme = stringPreferencesKey("theme")
        val selectedFps = stringPreferencesKey("selected_fps")
        val optimizationIntensity = floatPreferencesKey("optimization_intensity")
        val optimizationPackages = stringSetPreferencesKey("optimization_packages")
        val language = stringPreferencesKey("language")
        val sensorBiasX = floatPreferencesKey("sensor_bias_x")
        val sensorBiasY = floatPreferencesKey("sensor_bias_y")
        val sensorCalibrated = booleanPreferencesKey("sensor_calibrated")
        val networkAutoMode = booleanPreferencesKey("network_auto_mode")
        val networkGamePackage = stringPreferencesKey("network_game_package")
        val networkBoostOptions = stringSetPreferencesKey("network_boost_options")
        val externalConfigUri = stringPreferencesKey("external_config_uri")
        val externalConfigName = stringPreferencesKey("external_config_name")
    }

    val profile: Flow<Profile> = context.profileDataStore.data.map { p ->
        Profile(
            nickname = p[Keys.nickname].orEmpty(),
            avatarUri = p[Keys.avatarUri],
            registered = p[Keys.registered] == true,
            theme = p[Keys.theme] ?: "light",
            selectedFps = p[Keys.selectedFps] ?: "120",
            optimizationIntensity = p[Keys.optimizationIntensity] ?: 0.66f,
            optimizationPackages = p[Keys.optimizationPackages].orEmpty(),
            language = p[Keys.language] ?: "system",
            sensorBiasX = p[Keys.sensorBiasX] ?: 0f,
            sensorBiasY = p[Keys.sensorBiasY] ?: 0f,
            sensorCalibrated = p[Keys.sensorCalibrated] == true,
            networkAutoMode = p[Keys.networkAutoMode] == true,
            networkGamePackage = p[Keys.networkGamePackage]?.takeIf { it.isNotBlank() },
            networkBoostOptions = if (p.contains(Keys.networkBoostOptions)) {
                p[Keys.networkBoostOptions].orEmpty()
            } else {
                NetworkBoostOption.defaults
            },
            externalConfigUri = p[Keys.externalConfigUri]?.takeIf { it.isNotBlank() },
            externalConfigName = p[Keys.externalConfigName]?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun saveRegistration(nickname: String, avatarUri: String?) {
        context.profileDataStore.edit { p ->
            p[Keys.nickname] = nickname
            if (avatarUri != null) p[Keys.avatarUri] = avatarUri
            else p.remove(Keys.avatarUri)
            p[Keys.registered] = true
        }
    }

    suspend fun setAvatarUri(uri: String?) {
        context.profileDataStore.edit { p ->
            if (uri != null) p[Keys.avatarUri] = uri
            else p.remove(Keys.avatarUri)
        }
    }

    suspend fun setTheme(theme: String) {
        context.profileDataStore.edit { it[Keys.theme] = theme }
    }

    suspend fun setSelectedFps(id: String) {
        context.profileDataStore.edit { it[Keys.selectedFps] = id }
    }

    suspend fun setOptimizationIntensity(value: Float) {
        context.profileDataStore.edit { it[Keys.optimizationIntensity] = value.coerceIn(0f, 1f) }
    }

    suspend fun setOptimizationPackages(packages: Set<String>) {
        context.profileDataStore.edit { it[Keys.optimizationPackages] = packages }
    }

    suspend fun logout() {
        context.profileDataStore.edit { it.clear() }
    }

    suspend fun setLanguage(code: String) {
        context.profileDataStore.edit { it[Keys.language] = code }
    }

    suspend fun saveSensorCalibration(biasX: Float, biasY: Float) {
        context.profileDataStore.edit {
            it[Keys.sensorBiasX] = biasX
            it[Keys.sensorBiasY] = biasY
            it[Keys.sensorCalibrated] = true
        }
    }

    suspend fun setNetworkAutoMode(enabled: Boolean) {
        context.profileDataStore.edit { it[Keys.networkAutoMode] = enabled }
    }

    suspend fun setNetworkGamePackage(packageName: String?) {
        context.profileDataStore.edit { prefs ->
            if (packageName != null) prefs[Keys.networkGamePackage] = packageName
            else prefs.remove(Keys.networkGamePackage)
        }
    }

    suspend fun setNetworkBoostOptions(keys: Set<String>) {
        context.profileDataStore.edit { it[Keys.networkBoostOptions] = keys }
    }

    suspend fun setExternalConfig(uri: String?, displayName: String?) {
        context.profileDataStore.edit { prefs ->
            if (uri != null) prefs[Keys.externalConfigUri] = uri
            else prefs.remove(Keys.externalConfigUri)
            if (displayName != null) prefs[Keys.externalConfigName] = displayName
            else prefs.remove(Keys.externalConfigName)
        }
    }
}

data class Profile(
    val nickname: String,
    val avatarUri: String?,
    val registered: Boolean,
    val theme: String,
    val selectedFps: String,
    val optimizationIntensity: Float,
    val optimizationPackages: Set<String>,
    val language: String,
    val sensorBiasX: Float = 0f,
    val sensorBiasY: Float = 0f,
    val sensorCalibrated: Boolean = false,
    val networkAutoMode: Boolean = false,
    val networkGamePackage: String? = null,
    val networkBoostOptions: Set<String> = NetworkBoostOption.defaults,
    val externalConfigUri: String? = null,
    val externalConfigName: String? = null
)
