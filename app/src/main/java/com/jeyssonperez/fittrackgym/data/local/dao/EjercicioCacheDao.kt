package com.jeyssonperez.fittrackgym.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jeyssonperez.fittrackgym.data.local.entity.EjercicioCacheEntity

@Dao
interface EjercicioCacheDao {

    @Query("SELECT * FROM ejercicios_cache ORDER BY nombre ASC")
    suspend fun obtenerTodos(): List<EjercicioCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(lista: List<EjercicioCacheEntity>)
}
