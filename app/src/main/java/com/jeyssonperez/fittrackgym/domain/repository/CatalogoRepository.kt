package com.jeyssonperez.fittrackgym.domain.repository

import com.jeyssonperez.fittrackgym.domain.model.EjercicioRemoto

interface CatalogoRepository {
    suspend fun obtenerEjercicios(forzarRemoto: Boolean = false): Result<List<EjercicioRemoto>>
    suspend fun consultarClimaSede(ciudad: String, latitud: Double, longitud: Double): Result<String>
}
