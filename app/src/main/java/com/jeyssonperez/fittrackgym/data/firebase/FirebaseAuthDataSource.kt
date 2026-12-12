package com.jeyssonperez.fittrackgym.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jeyssonperez.fittrackgym.domain.model.Usuario
import kotlinx.coroutines.tasks.await

class FirebaseAuthDataSource(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getUsuarioActual(): Usuario? {
        val user = auth.currentUser ?: return null
        return Usuario(
            uid = user.uid,
            nombre = user.displayName ?: "Entrenador",
            correo = user.email ?: ""
        )
    }

    suspend fun obtenerPerfilCompleto(): Usuario? {
        val user = auth.currentUser ?: return null
        return try {
            val doc = firestore.collection("usuarios").document(user.uid).get().await()
            val nombre = doc.getString("nombre") ?: user.displayName ?: "Entrenador"
            val correo = doc.getString("correo") ?: user.email ?: ""
            Usuario(uid = user.uid, nombre = nombre, correo = correo)
        } catch (_: Exception) {
            getUsuarioActual()
        }
    }

    suspend fun iniciarSesion(correo: String, password: String): Usuario {
        val result = auth.signInWithEmailAndPassword(correo, password).await()
        val user = result.user ?: throw IllegalStateException("No se pudo recuperar el usuario.")
        return obtenerPerfilCompleto() ?: Usuario(uid = user.uid, nombre = "Entrenador", correo = correo)
    }

    suspend fun registrarUsuario(nombre: String, correo: String, password: String): Usuario {
        val result = auth.createUserWithEmailAndPassword(correo, password).await()
        val uid = result.user?.uid ?: throw IllegalStateException("Error al crear cuenta en Firebase.")
        val datos = hashMapOf(
            "nombre" to nombre,
            "correo" to correo,
            "creadoEn" to System.currentTimeMillis()
        )
        firestore.collection("usuarios").document(uid).set(datos).await()
        return Usuario(uid = uid, nombre = nombre, correo = correo)
    }

    fun cerrarSesion() {
        auth.signOut()
    }
}
