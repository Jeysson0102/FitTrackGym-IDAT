package com.jeyssonperez.fittrackgym.data.repository

import com.jeyssonperez.fittrackgym.data.firebase.FirebaseAuthDataSource
import com.jeyssonperez.fittrackgym.domain.model.Usuario
import com.jeyssonperez.fittrackgym.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authDataSource: FirebaseAuthDataSource
) : AuthRepository {

    override fun getUsuarioActual(): Usuario? = authDataSource.getUsuarioActual()

    override suspend fun obtenerPerfilCompleto(): Usuario? = authDataSource.obtenerPerfilCompleto()

    override suspend fun iniciarSesion(correo: String, password: String): Result<Usuario> {
        return runCatching { authDataSource.iniciarSesion(correo, password) }
    }

    override suspend fun registrarUsuario(
        nombre: String,
        correo: String,
        password: String
    ): Result<Usuario> {
        return runCatching { authDataSource.registrarUsuario(nombre, correo, password) }
    }

    override fun cerrarSesion() {
        authDataSource.cerrarSesion()
    }
}
