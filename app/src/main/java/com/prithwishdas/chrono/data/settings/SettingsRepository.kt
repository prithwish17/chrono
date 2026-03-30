package com.prithwishdas.chrono.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.prithwishdas.chrono.ui.ClockStylePreset
import com.prithwishdas.chrono.ui.ClockThemePreset
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.clockSettingsDataStore by preferencesDataStore(name = "clock_settings")

class SettingsRepository(private val context: Context) {
    val settings: Flow<ClockSettings> = context.clockSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences.toClockSettings()
        }

    suspend fun updateUse24HourTime(enabled: Boolean) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.Use24HourTime] = enabled
        }
    }

    suspend fun updateScreenBrightness(value: Float) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.ScreenBrightness] = value.coerceIn(0.1f, 1.0f)
        }
    }

    suspend fun updateManualLocation(query: String) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.ManualLocation] = query.trim()
        }
    }

    suspend fun updateKioskMode(enabled: Boolean) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.KioskModeEnabled] = enabled
        }
    }

    suspend fun updateClockStyle(styleKey: String) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.ClockStyle] = styleKey
        }
    }

    suspend fun updateClockTheme(themeKey: String) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.ClockTheme] = themeKey
        }
    }

    suspend fun updateBurnInProtection(enabled: Boolean) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.BurnInProtectionEnabled] = enabled
        }
    }

    suspend fun updateAutoStartOnBoot(enabled: Boolean) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.AutoStartOnBootEnabled] = enabled
        }
    }

    private fun Preferences.toClockSettings(): ClockSettings = ClockSettings(
        use24HourTime = this[Keys.Use24HourTime] ?: true,
        screenBrightness = this[Keys.ScreenBrightness] ?: 0.75f,
        manualLocation = this[Keys.ManualLocation] ?: "",
        kioskModeEnabled = this[Keys.KioskModeEnabled] ?: false,
        clockStyleKey = this[Keys.ClockStyle] ?: ClockStylePreset.Focused.storageKey,
        clockThemeKey = this[Keys.ClockTheme] ?: ClockThemePreset.Midnight.storageKey,
        burnInProtectionEnabled = this[Keys.BurnInProtectionEnabled] ?: true,
        autoStartOnBootEnabled = this[Keys.AutoStartOnBootEnabled] ?: false
    )

    private object Keys {
        val Use24HourTime = booleanPreferencesKey("use_24_hour_time")
        val ScreenBrightness = floatPreferencesKey("screen_brightness")
        val ManualLocation = stringPreferencesKey("manual_location")
        val KioskModeEnabled = booleanPreferencesKey("kiosk_mode_enabled")
        val ClockStyle = stringPreferencesKey("clock_style")
        val ClockTheme = stringPreferencesKey("clock_theme")
        val BurnInProtectionEnabled = booleanPreferencesKey("burn_in_protection_enabled")
        val AutoStartOnBootEnabled = booleanPreferencesKey("auto_start_on_boot_enabled")
    }
}

data class ClockSettings(
    val use24HourTime: Boolean = true,
    val screenBrightness: Float = 0.75f,
    val manualLocation: String = "",
    val kioskModeEnabled: Boolean = false,
    val clockStyleKey: String = ClockStylePreset.Focused.storageKey,
    val clockThemeKey: String = ClockThemePreset.Midnight.storageKey,
    val burnInProtectionEnabled: Boolean = true,
    val autoStartOnBootEnabled: Boolean = false
)