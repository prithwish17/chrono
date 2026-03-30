package com.prithwishdas.chrono.data.weather

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Locale

class WeatherRepository {
    private val forecastApi: ForecastApi
    private val reverseGeocodingApi: ReverseGeocodingApi

    init {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logger)
            .build()

        forecastApi = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ForecastApi::class.java)

        reverseGeocodingApi = Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReverseGeocodingApi::class.java)
    }

    suspend fun fetchWeather(latitude: Double, longitude: Double): WeatherSnapshot {
        val forecast = forecastApi.getForecast(latitude = latitude, longitude = longitude)
        val location = reverseGeocodingApi.reverseGeocode(latitude = latitude, longitude = longitude)
            .results
            .orEmpty()
            .firstOrNull()

        val current = requireNotNull(forecast.current)
        val temperature = String.format(Locale.getDefault(), "%.0f°C", current.temperature_2m)
        val description = weatherDescription(current.weather_code)
        val placeName = listOfNotNull(location?.name, location?.admin1)
            .joinToString()
            .ifBlank { location?.country ?: "Current location" }

        return WeatherSnapshot(
            temperature = temperature,
            description = description,
            locationName = placeName
        )
    }

    suspend fun fetchWeatherForQuery(query: String): WeatherSnapshot {
        val place = reverseGeocodingApi.searchLocation(name = query)
            .results
            .orEmpty()
            .firstOrNull()
            ?: error("Location not found")

        val latitude = place.latitude ?: error("Missing latitude")
        val longitude = place.longitude ?: error("Missing longitude")
        val snapshot = fetchWeather(latitude = latitude, longitude = longitude)

        return snapshot.copy(
            locationName = listOfNotNull(place.name, place.admin1, place.country)
                .joinToString()
                .ifBlank { snapshot.locationName }
        )
    }

    private fun weatherDescription(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2, 3 -> "Partly cloudy"
        45, 48 -> "Fog"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67 -> "Rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Storm"
        else -> "Weather unavailable"
    }
}

data class WeatherSnapshot(
    val temperature: String,
    val description: String,
    val locationName: String
)