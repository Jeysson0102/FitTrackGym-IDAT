package com.jeyssonperez.fittrackgym.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeyssonperez.fittrackgym.domain.model.UiState
import com.jeyssonperez.fittrackgym.domain.model.Usuario
import com.jeyssonperez.fittrackgym.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _authState = MutableStateFlow<UiState<Usuario>>(UiState.Idle)
    val authState: StateFlow<UiState<Usuario>> = _authState.asStateFlow()

    fun haySesionActiva(): Boolean = authRepository.getUsuarioActual() != null

    fun iniciarSesion(correo: String, password: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            authRepository.iniciarSesion(correo, password)
                .onSuccess { _authState.value = UiState.Success(it) }
                .onFailure {
                    _authState.value = UiState.Error(
                        it.localizedMessage ?: "Correo o contrasena incorrectos."
                    )
                }
        }
    }

    fun registrarUsuario(nombre: String, correo: String, password: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            authRepository.registrarUsuario(nombre, correo, password)
                .onSuccess { _authState.value = UiState.Success(it) }
                .onFailure {
                    _authState.value = UiState.Error(
                        it.localizedMessage ?: "No se pudo completar el registro."
                    )
                }
        }
    }

    fun resetState() {
        _authState.value = UiState.Idle
    }
}
