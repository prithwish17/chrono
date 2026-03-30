package com.prithwishdas.chrono.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.prithwishdas.chrono.data.connectivity.NetworkMonitor
import com.prithwishdas.chrono.data.location.LocationRepository
import com.prithwishdas.chrono.data.settings.ClockSettings
import com.prithwishdas.chrono.data.settings.SettingsRepository
import com.prithwishdas.chrono.data.weather.WeatherRepository
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClockViewModel(application: Application) : AndroidViewModel(application) {
    private val networkMonitor = NetworkMonitor(application)
    private val locationRepository = LocationRepository(application)
    private val weatherRepository = WeatherRepository()
    private val settingsRepository = SettingsRepository(application)

    private val _uiState = MutableStateFlow(ClockUiState())
    val uiState: StateFlow<ClockUiState> = _uiState.asStateFlow()
    val settings: StateFlow<ClockSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ClockSettings()
    )

    private var locationPermissionGranted = false
    private val weatherRefreshRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        observeClock()
        observeConnectivity()
        observeSettings()
        observeRefreshRequests()
    }

    fun setLocationPermissionGranted(granted: Boolean) {
        locationPermissionGranted = granted
        _uiState.update { state ->
            if (granted || settings.value.manualLocation.isNotBlank()) {
                state
            } else {
                state.copy(
                    weatherAvailable = false,
                    weatherTemperature = "",
                    weatherStatus = "Location access needed for weather",
                    weatherDetails = "Enable location access or set a manual city in settings.",
                    lastWeatherRefresh = ""
                )
            }
        }

        if (granted && _uiState.value.isOnline) {
            requestWeatherRefresh()
        }
    }

    fun requestWeatherRefresh() {
        weatherRefreshRequests.tryEmit(Unit)
    }

    fun updateUse24HourTime(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateUse24HourTime(enabled)
        }
    }

    fun updateScreenBrightness(value: Float) {
        viewModelScope.launch {
            settingsRepository.updateScreenBrightness(value)
        }
    }

    fun updateManualLocation(query: String) {
        viewModelScope.launch {
            settingsRepository.updateManualLocation(query)
        }
    }

    fun updateKioskMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateKioskMode(enabled)
        }
    }

    fun updateClockStyle(styleKey: String) {
        viewModelScope.launch {
            settingsRepository.updateClockStyle(styleKey)
        }
    }

    fun updateClockTheme(themeKey: String) {
        viewModelScope.launch {
            settingsRepository.updateClockTheme(themeKey)
        }
    }

    fun updateBurnInProtection(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateBurnInProtection(enabled)
        }
    }

    fun updateAutoStartOnBoot(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateAutoStartOnBoot(enabled)
        }
    }

    private suspend fun refreshWeather() {
        val currentSettings = settings.value

        if (!_uiState.value.isOnline) {
            _uiState.update {
                it.copy(
                    weatherAvailable = false,
                    weatherTemperature = "",
                    weatherStatus = "Offline",
                    weatherDetails = "Connect to the internet to load weather",
                    lastWeatherRefresh = ""
                )
            }
            return
        }

        if (currentSettings.manualLocation.isBlank() && !locationPermissionGranted) {
            _uiState.update {
                it.copy(
                    weatherAvailable = false,
                    weatherTemperature = "",
                    weatherStatus = "Location access needed for weather",
                    weatherDetails = "Enable location access or set a manual city in settings.",
                    lastWeatherRefresh = ""
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                weatherAvailable = false,
                weatherTemperature = "",
                weatherStatus = "Updating weather...",
                weatherDetails = "",
                lastWeatherRefresh = ""
            )
        }

        runCatching {
            if (currentSettings.manualLocation.isNotBlank()) {
                weatherRepository.fetchWeatherForQuery(currentSettings.manualLocation)
            } else {
                val location = requireNotNull(locationRepository.getCurrentLocation())
                weatherRepository.fetchWeather(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            }
        }.onSuccess { snapshot ->
            _uiState.update {
                it.copy(
                    weatherAvailable = true,
                    weatherTemperature = snapshot.temperature,
                    weatherStatus = snapshot.description,
                    weatherDetails = "",
                    locationName = snapshot.locationName,
                    lastWeatherRefresh = "Updated just now"
                )
            }
        }.onFailure {
            _uiState.update {
                it.copy(
                    weatherAvailable = false,
                    weatherTemperature = "",
                    weatherStatus = "Weather unavailable",
                    weatherDetails = if (currentSettings.manualLocation.isBlank()) {
                        "Check location and internet access"
                    } else {
                        "Check the city name or internet access"
                    },
                    lastWeatherRefresh = ""
                )
            }
        }
    }

    private fun observeClock() {
        viewModelScope.launch {
            while (true) {
                val now = LocalDateTime.now()
                val use24HourTime = settings.value.use24HourTime
                val hourText = now.format(
                    if (use24HourTime) HOUR_FORMATTER_24 else HOUR_FORMATTER_12
                )
                val minuteText = now.format(MINUTE_FORMATTER)
                val secondsText = now.format(SECONDS_FORMATTER)
                val meridiemText = if (use24HourTime) {
                    ""
                } else {
                    now.format(MERIDIEM_FORMATTER).uppercase(Locale.getDefault())
                }

                _uiState.update {
                    it.copy(
                        timeText = "$hourText:$minuteText",
                        hourText = hourText,
                        minuteText = minuteText,
                        secondsText = secondsText,
                        meridiemText = meridiemText,
                        dateText = now.format(DATE_FORMATTER),
                        timezoneText = ZoneId.systemDefault().id.replace('_', ' ')
                    )
                }
                delay(1_000)
            }
        }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { connected ->
                _uiState.update { it.copy(isOnline = connected) }
                if (connected) {
                    requestWeatherRefresh()
                } else {
                    _uiState.update {
                        it.copy(
                            weatherAvailable = false,
                            weatherTemperature = "",
                            weatherStatus = "Offline",
                            weatherDetails = "Connect to the internet to load weather",
                            lastWeatherRefresh = ""
                        )
                    }
                }
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settings.collect { currentSettings ->
                _uiState.update {
                    it.copy(
                        brightnessPercent = (currentSettings.screenBrightness * 100).toInt(),
                        manualLocation = currentSettings.manualLocation,
                        kioskModeEnabled = currentSettings.kioskModeEnabled,
                        use24HourTime = currentSettings.use24HourTime,
                        burnInProtectionEnabled = currentSettings.burnInProtectionEnabled,
                        autoStartOnBootEnabled = currentSettings.autoStartOnBootEnabled
                    )
                }
                requestWeatherRefresh()
            }
        }
    }

    private fun observeRefreshRequests() {
        viewModelScope.launch {
            weatherRefreshRequests.collect {
                refreshWeather()
            }
        }
    }

    companion object {
        private val HOUR_FORMATTER_24 = DateTimeFormatter.ofPattern("HH", Locale.getDefault())
        private val HOUR_FORMATTER_12 = DateTimeFormatter.ofPattern("hh", Locale.getDefault())
        private val MINUTE_FORMATTER = DateTimeFormatter.ofPattern("mm", Locale.getDefault())
        private val SECONDS_FORMATTER = DateTimeFormatter.ofPattern("ss", Locale.getDefault())
        private val MERIDIEM_FORMATTER = DateTimeFormatter.ofPattern("a", Locale.getDefault())
        private val DATE_FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())
    }
}

data class ClockUiState(
    val timeText: String = "00:00",
    val hourText: String = "00",
    val minuteText: String = "00",
    val secondsText: String = "00",
    val meridiemText: String = "",
    val dateText: String = "",
    val timezoneText: String = "",
    val isOnline: Boolean = false,
    val weatherAvailable: Boolean = false,
    val weatherTemperature: String = "",
    val locationName: String = "Awaiting location",
    val weatherStatus: String = "Waiting for connection",
    val weatherDetails: String = "",
    val lastWeatherRefresh: String = "",
    val brightnessPercent: Int = 75,
    val manualLocation: String = "",
    val kioskModeEnabled: Boolean = false,
    val use24HourTime: Boolean = true,
    val burnInProtectionEnabled: Boolean = true,
    val autoStartOnBootEnabled: Boolean = false
)