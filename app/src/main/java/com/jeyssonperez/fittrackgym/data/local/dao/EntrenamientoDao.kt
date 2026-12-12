package com.jeyssonperez.fittrackgym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jeyssonperez.fittrackgym.data.local.entity.EntrenamientoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EntrenamientoDao {

    @Query("SELECT * FROM entrenamientos WHERE userId = :userId AND syncStatus != 'PENDING_DELETE' ORDER BY fechaRegistro DESC")
    fun observarActivos(userId: String): Flow<List<EntrenamientoEntity>>

    @Query("SELECT COUNT(*) FROM entrenamientos WHERE userId = :userId AND syncStatus != 'SYNCED'")
    fun contarPendientesSync(userId: String): Flow<Int>

    @Query("SELECT * FROM entrenamientos WHERE userId = :userId AND syncStatus != 'SYNCED'")
    suspend fun obtenerPendientes(userId: String): List<EntrenamientoEntity>

    @Query("SELECT * FROM entrenamientos WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: String): EntrenamientoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOActualizar(entity: EntrenamientoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarVarios(entities: List<EntrenamientoEntity>)

    @Query("UPDATE entrenamientos SET syncStatus = :nuevoEstado, updatedAt = :timestamp WHERE id = :id")
    suspend fun actualizarEstadoSync(id: String, nuevoEstado: String, timestamp: Long)

    @Query("DELETE FROM entrenamientos WHERE id = :id")
    suspend fun eliminarFisicamente(id: String)
}
