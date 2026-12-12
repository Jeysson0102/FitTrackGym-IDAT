package com.jeyssonperez.fittrackgym.data.remote.api

import com.jeyssonperez.fittrackgym.data.remote.dto.ClimaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApiService {
    @GET("v1/forecast")
    suspend fun obtenerClimaActual(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current_weather") currentWeather: Boolean = true
    ): ClimaResponseDto
}
