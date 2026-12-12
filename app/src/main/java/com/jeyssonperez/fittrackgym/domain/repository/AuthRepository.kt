package com.jeyssonperez.fittrackgym.domain.repository

import com.jeyssonperez.fittrackgym.domain.model.Usuario

interface AuthRepository {
    fun getUsuarioActual(): Usuario?
    suspend fun obtenerPerfilCompleto(): Usuario?
    suspend fun iniciarSesion(correo: String, password: String): Result<Usuario>
    suspend fun registrarUsuario(nombre: String, correo: String, password: String): Result<Usuario>
    fun cerrarSesion()
}
