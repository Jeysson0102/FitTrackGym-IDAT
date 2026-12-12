package com.jeyssonperez.fittrackgym.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jeyssonperez.fittrackgym.domain.model.EjercicioRemoto

@Entity(tableName = "ejercicios_cache")
data class EjercicioCacheEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val categoria: String,
    val descripcion: String
) {
    fun toDomain(): EjercicioRemoto = EjercicioRemoto(id, nombre, categoria, descripcion)

    companion object {
        fun fromDomain(e: EjercicioRemoto) = EjercicioCacheEntity(e.id, e.nombre, e.categoria, e.descripcion)
    }
}
