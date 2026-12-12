package com.jeyssonperez.fittrackgym.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import com.jeyssonperez.fittrackgym.domain.model.SyncStatus

@Entity(tableName = "entrenamientos")
data class EntrenamientoEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val clienteNombre: String,
    val tituloRutina: String,
    val grupoMuscular: String,
    val series: Int,
    val repeticiones: Int,
    val pesoKg: Double,
    val duracionMin: Int,
    val observaciones: String,
    val fotoProgresoUrl: String?,
    val fotoLocalUri: String?,
    val fechaRegistro: Long,
    val updatedAt: Long,
    val syncStatus: String
) {
    fun toDomain(): Entrenamiento = Entrenamiento(
        id = id,
        userId = userId,
        clienteNombre = clienteNombre,
        tituloRutina = tituloRutina,
        grupoMuscular = grupoMuscular,
        series = series,
        repeticiones = repeticiones,
        pesoKg = pesoKg,
        duracionMin = duracionMin,
        observaciones = observaciones,
        fotoProgresoUrl = fotoProgresoUrl,
        fotoLocalUri = fotoLocalUri,
        fechaRegistro = fechaRegistro,
        updatedAt = updatedAt,
        syncStatus = runCatching { SyncStatus.valueOf(syncStatus) }.getOrDefault(SyncStatus.PENDING_SYNC)
    )

    companion object {
        fun fromDomain(item: Entrenamiento): EntrenamientoEntity = EntrenamientoEntity(
            id = item.id,
            userId = item.userId,
            clienteNombre = item.clienteNombre,
            tituloRutina = item.tituloRutina,
            grupoMuscular = item.grupoMuscular,
            series = item.series,
            repeticiones = item.repeticiones,
            pesoKg = item.pesoKg,
            duracionMin = item.duracionMin,
            observaciones = item.observaciones,
            fotoProgresoUrl = item.fotoProgresoUrl,
            fotoLocalUri = item.fotoLocalUri,
            fechaRegistro = item.fechaRegistro,
            updatedAt = item.updatedAt,
            syncStatus = item.syncStatus.name
        )
    }
}
