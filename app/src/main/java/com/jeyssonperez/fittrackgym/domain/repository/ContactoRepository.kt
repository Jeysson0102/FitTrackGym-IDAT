package com.jeyssonperez.fittrackgym.domain.repository

interface ContactoRepository {
    suspend fun enviarConsulta(
        userId: String,
        nombres: String,
        correo: String,
        celular: String,
        mensaje: String
    ): Result<Unit>
}
