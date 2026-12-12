package com.jeyssonperez.fittrackgym.data.remote.api

import com.jeyssonperez.fittrackgym.data.remote.dto.WgerExerciseListDto
import retrofit2.http.GET
import retrofit2.http.Query

interface FitnessApiService {
    @GET("api/v2/exerciseinfo/")
    suspend fun obtenerEjercicios(
        @Query("limit") limit: Int = 25,
        @Query("offset") offset: Int = 0
    ): WgerExerciseListDto
}
