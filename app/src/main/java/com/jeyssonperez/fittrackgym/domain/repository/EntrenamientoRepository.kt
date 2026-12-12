package com.jeyssonperez.fittrackgym.domain.repository

import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import kotlinx.coroutines.flow.Flow

interface EntrenamientoRepository {
    fun observarEntrenamientos(userId: String): Flow<List<Entrenamiento>>
    fun observarPendientesSync(userId: String): Flow<Int>
    suspend fun guardarEntrenamiento(entrenamiento: Entrenamiento): Result<Unit>
    suspend fun eliminarEntrenamiento(id: String): Result<Unit>
    suspend fun sincronizarConNube(userId: String): Result<Int>
}
