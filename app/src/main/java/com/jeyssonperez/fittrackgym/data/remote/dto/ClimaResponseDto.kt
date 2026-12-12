package com.jeyssonperez.fittrackgym.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ClimaResponseDto(
    @SerializedName("current_weather") val currentWeather: CurrentWeatherDto? = null
)

data class CurrentWeatherDto(
    @SerializedName("temperature") val temperature: Double = 0.0,
    @SerializedName("windspeed") val windspeed: Double = 0.0
)
