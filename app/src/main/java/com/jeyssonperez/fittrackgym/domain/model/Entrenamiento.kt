package com.jeyssonperez.fittrackgym.domain.model

enum class SyncStatus {
    SYNCED,
    PENDING_SYNC,
    PENDING_DELETE
}

data class Entrenamiento(
    val id: String,
    val userId: String,
    val clienteNombre: String,
    val tituloRutina: String,
    val grupoMuscular: String,
    val series: Int,
    val repeticiones: Int,
    val pesoKg: Double,
    val duracionMin: Int,
    val observaciones: String,
    val fotoProgresoUrl: String? = null,
    val fotoLocalUri: String? = null,
    val fechaRegistro: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING_SYNC
)
