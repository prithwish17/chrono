package com.prithwishdas.chrono.data.weather

import retrofit2.http.GET
import retrofit2.http.Query

interface ForecastApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code",
        @Query("timezone") timezone: String = "auto"
    ): ForecastResponse
}

interface ReverseGeocodingApi {
    @GET("v1/reverse")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): ReverseGeocodingResponse

    @GET("v1/search")
    suspend fun searchLocation(
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): ReverseGeocodingResponse
}

data class ForecastResponse(
    val current: CurrentWeatherDto?
)

data class CurrentWeatherDto(
    val temperature_2m: Double,
    val weather_code: Int
)

data class ReverseGeocodingResponse(
    val results: List<ReverseLocationDto>?
)

data class ReverseLocationDto(
    val name: String?,
    val admin1: String?,
    val country: String?,
    val latitude: Double?,
    val longitude: Double?
)