package com.jeyssonperez.fittrackgym.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import com.jeyssonperez.fittrackgym.domain.model.SyncStatus
import kotlinx.coroutines.tasks.await

class FirestoreDataSource(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val COL_ENTRENAMIENTOS = "entrenamientos"
        private const val COL_CONTACTOS = "contactos"
    }

    // Usa el mismo UUID como documentId y merge() para evitar duplicados en sincronizacion
    suspend fun guardarEntrenamiento(item: Entrenamiento) {
        val data = hashMapOf(
            "id" to item.id,
            "userId" to item.userId,
            "clienteNombre" to item.clienteNombre,
            "tituloRutina" to item.tituloRutina,
            "grupoMuscular" to item.grupoMuscular,
            "series" to item.series,
            "repeticiones" to item.repeticiones,
            "pesoKg" to item.pesoKg,
            "duracionMin" to item.duracionMin,
            "observaciones" to item.observaciones,
            "fotoProgresoUrl" to item.fotoProgresoUrl,
            "fechaRegistro" to item.fechaRegistro,
            "updatedAt" to item.updatedAt
        )
        db.collection(COL_ENTRENAMIENTOS)
            .document(item.id)
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun eliminarEntrenamiento(id: String) {
        db.collection(COL_ENTRENAMIENTOS).document(id).delete().await()
    }

    suspend fun obtenerEntrenamientosRemotos(userId: String): List<Entrenamiento> {
        val snapshot = db.collection(COL_ENTRENAMIENTOS)
            .whereEqualTo("userId", userId)
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val id = doc.getString("id") ?: doc.id
            Entrenamiento(
                id = id,
                userId = doc.getString("userId") ?: userId,
                clienteNombre = doc.getString("clienteNombre") ?: "",
                tituloRutina = doc.getString("tituloRutina") ?: "",
                grupoMuscular = doc.getString("grupoMuscular") ?: "",
                series = (doc.getLong("series") ?: 0L).toInt(),
                repeticiones = (doc.getLong("repeticiones") ?: 0L).toInt(),
                pesoKg = doc.getDouble("pesoKg") ?: 0.0,
                duracionMin = (doc.getLong("duracionMin") ?: 0L).toInt(),
                observaciones = doc.getString("observaciones") ?: "",
                fotoProgresoUrl = doc.getString("fotoProgresoUrl"),
                fotoLocalUri = null,
                fechaRegistro = doc.getLong("fechaRegistro") ?: System.currentTimeMillis(),
                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis(),
                syncStatus = SyncStatus.SYNCED
            )
        }
    }

    suspend fun guardarConsultaContacto(
        userId: String,
        nombres: String,
        correo: String,
        celular: String,
        mensaje: String
    ) {
        val datos = hashMapOf(
            "userId" to userId,
            "nombres" to nombres,
            "correo" to correo,
            "celular" to celular,
            "mensaje" to mensaje,
            "fecha" to System.currentTimeMillis()
        )
        db.collection(COL_CONTACTOS).add(datos).await()
    }
}
