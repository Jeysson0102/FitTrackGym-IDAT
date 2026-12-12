package com.jeyssonperez.fittrackgym.data.repository

import com.jeyssonperez.fittrackgym.data.firebase.FirestoreDataSource
import com.jeyssonperez.fittrackgym.domain.repository.ContactoRepository

class ContactoRepositoryImpl(
    private val firestore: FirestoreDataSource
) : ContactoRepository {
    override suspend fun enviarConsulta(
        userId: String,
        nombres: String,
        correo: String,
        celular: String,
        mensaje: String
    ): Result<Unit> {
        return runCatching {
            firestore.guardarConsultaContacto(userId, nombres, correo, celular, mensaje)
        }
    }
}
