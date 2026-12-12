package com.jeyssonperez.fittrackgym.data.repository

import com.jeyssonperez.fittrackgym.data.firebase.FirebaseStorageDataSource
import com.jeyssonperez.fittrackgym.data.firebase.FirestoreDataSource
import com.jeyssonperez.fittrackgym.data.local.dao.EntrenamientoDao
import com.jeyssonperez.fittrackgym.data.local.entity.EntrenamientoEntity
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import com.jeyssonperez.fittrackgym.domain.model.SyncStatus
import com.jeyssonperez.fittrackgym.domain.repository.EntrenamientoRepository
import com.jeyssonperez.fittrackgym.sync.NetworkMonitor
import com.jeyssonperez.fittrackgym.sync.SyncScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EntrenamientoRepositoryImpl(
    private val dao: EntrenamientoDao,
    private val firestore: FirestoreDataSource,
    private val storage: FirebaseStorageDataSource,
    private val networkMonitor: NetworkMonitor,
    private val syncScheduler: SyncScheduler
) : EntrenamientoRepository {

    override fun observarEntrenamientos(userId: String): Flow<List<Entrenamiento>> {
        return dao.observarActivos(userId).map { list -> list.map { it.toDomain() } }
    }

    override fun observarPendientesSync(userId: String): Flow<Int> {
        return dao.contarPendientesSync(userId)
    }

    override suspend fun guardarEntrenamiento(entrenamiento: Entrenamiento): Result<Unit> {
        return runCatching {
            val pendiente = entrenamiento.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = SyncStatus.PENDING_SYNC
            )
            // 1. Offline-first: siempre guardamos primero en Room (SQLite)
            dao.insertarOActualizar(EntrenamientoEntity.fromDomain(pendiente))

            // 2. Si hay internet, intentamos sincronizar inmediatamente; si falla, WorkManager reintenta
            if (networkMonitor.hayConexionAhora()) {
                val synced = intentarSubirElemento(pendiente)
                if (!synced) syncScheduler.programarSincronizacionInmediata()
            } else {
                syncScheduler.programarSincronizacionInmediata()
            }
        }
    }

    override suspend fun eliminarEntrenamiento(id: String): Result<Unit> {
        return runCatching {
            if (networkMonitor.hayConexionAhora()) {
                try {
                    firestore.eliminarEntrenamiento(id)
                    dao.eliminarFisicamente(id)
                } catch (_: Exception) {
                    dao.actualizarEstadoSync(id, SyncStatus.PENDING_DELETE.name, System.currentTimeMillis())
                    syncScheduler.programarSincronizacionInmediata()
                }
            } else {
                dao.actualizarEstadoSync(id, SyncStatus.PENDING_DELETE.name, System.currentTimeMillis())
                syncScheduler.programarSincronizacionInmediata()
            }
        }
    }

    override suspend fun sincronizarConNube(userId: String): Result<Int> {
        return runCatching {
            if (!networkMonitor.hayConexionAhora()) {
                throw IllegalStateException("Sin conexion a internet. Se sincronizara automaticamente al reconectar.")
            }

            var cambiosProcesados = 0
            // Fase A: Subir cambios locales pendientes (creaciones, ediciones y eliminaciones)
            val pendientes = dao.obtenerPendientes(userId).map { it.toDomain() }
            for (item in pendientes) {
                when (item.syncStatus) {
                    SyncStatus.PENDING_DELETE -> {
                        firestore.eliminarEntrenamiento(item.id)
                        dao.eliminarFisicamente(item.id)
                        cambiosProcesados++
                    }
                    SyncStatus.PENDING_SYNC -> {
                        if (intentarSubirElemento(item)) {
                            cambiosProcesados++
                        }
                    }
                    SyncStatus.SYNCED -> Unit
                }
            }

            // Fase B: Descargar registros de Firestore evitando duplicados y respetando ultima actualizacion
            val remotos = firestore.obtenerEntrenamientosRemotos(userId)
            for (remoto in remotos) {
                val local = dao.obtenerPorId(remoto.id)?.toDomain()
                if (local == null) {
                    dao.insertarOActualizar(EntrenamientoEntity.fromDomain(remoto))
                    cambiosProcesados++
                } else if (local.syncStatus == SyncStatus.SYNCED && remoto.updatedAt > local.updatedAt) {
                    dao.insertarOActualizar(EntrenamientoEntity.fromDomain(remoto))
                    cambiosProcesados++
                }
            }
            cambiosProcesados
        }
    }

    private suspend fun intentarSubirElemento(item: Entrenamiento): Boolean {
        return try {
            var urlFinal = item.fotoProgresoUrl
            if (!item.fotoLocalUri.isNullOrBlank() && urlFinal.isNullOrBlank()) {
                urlFinal = storage.subirFotoProgreso(item.userId, item.id, item.fotoLocalUri)
            }
            val actualizado = item.copy(
                fotoProgresoUrl = urlFinal,
                syncStatus = SyncStatus.SYNCED
            )
            firestore.guardarEntrenamiento(actualizado)
            dao.insertarOActualizar(EntrenamientoEntity.fromDomain(actualizado))
            true
        } catch (_: Exception) {
            false
        }
    }
}
