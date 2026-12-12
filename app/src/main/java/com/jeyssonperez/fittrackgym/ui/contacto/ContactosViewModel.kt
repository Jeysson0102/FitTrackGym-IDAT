package com.jeyssonperez.fittrackgym.ui.contacto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeyssonperez.fittrackgym.domain.model.UiState
import com.jeyssonperez.fittrackgym.domain.repository.AuthRepository
import com.jeyssonperez.fittrackgym.domain.repository.ContactoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ContactosViewModel(
    private val authRepository: AuthRepository,
    private val contactoRepository: ContactoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val estado: StateFlow<UiState<Unit>> = _estado.asStateFlow()

    fun enviarConsulta(nombres: String, correo: String, celular: String, mensaje: String) {
        val userId = authRepository.getUsuarioActual()?.uid.orEmpty()
        viewModelScope.launch {
            _estado.value = UiState.Loading
            contactoRepository.enviarConsulta(userId, nombres, correo, celular, mensaje)
                .onSuccess { _estado.value = UiState.Success(Unit) }
                .onFailure { _estado.value = UiState.Error(it.localizedMessage ?: "Error al enviar") }
        }
    }

    fun reset() {
        _estado.value = UiState.Idle
    }
}
