package com.jeyssonperez.fittrackgym.ui.entrenamientos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import com.jeyssonperez.fittrackgym.domain.model.SyncStatus
import com.jeyssonperez.fittrackgym.domain.repository.AuthRepository
import com.jeyssonperez.fittrackgym.domain.repository.EntrenamientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class EntrenamientosViewModel(
    private val authRepository: AuthRepository,
    private val repository: EntrenamientoRepository
) : ViewModel() {

    private val userId: String = authRepository.getUsuarioActual()?.uid.orEmpty()
    private val _filtro = MutableStateFlow("")
    private val _grupoFiltro = MutableStateFlow("Todos")
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    val entrenamientos: StateFlow<List<Entrenamiento>> =
        combine(
            repository.observarEntrenamientos(userId),
            _filtro,
            _grupoFiltro
        ) { lista, query, grupo ->
            lista.filter { item ->
                val coincideGrupo = grupo == "Todos" ||
                        item.grupoMuscular.contains(grupo, ignoreCase = true)
                val coincideTexto = query.isBlank() ||
                        item.clienteNombre.contains(query, ignoreCase = true) ||
                        item.tituloRutina.contains(query, ignoreCase = true) ||
                        item.grupoMuscular.contains(query, ignoreCase = true)
                coincideGrupo && coincideTexto
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun actualizarFiltro(texto: String) {
        _filtro.value = texto
    }

    fun actualizarGrupoFiltro(grupo: String) {
        _grupoFiltro.value = grupo
    }

    fun guardar(
        idExistente: String?,
        clienteNombre: String,
        tituloRutina: String,
        grupoMuscular: String,
        series: Int,
        repeticiones: Int,
        pesoKg: Double,
        duracionMin: Int,
        observaciones: String,
        fotoUrlExistente: String?,
        fotoLocalUri: String?
    ) {
        viewModelScope.launch {
            val item = Entrenamiento(
                id = idExistente ?: UUID.randomUUID().toString(),
                userId = userId,
                clienteNombre = clienteNombre,
                tituloRutina = tituloRutina,
                grupoMuscular = grupoMuscular,
                series = series,
                repeticiones = repeticiones,
                pesoKg = pesoKg,
                duracionMin = duracionMin,
                observaciones = observaciones,
                fotoProgresoUrl = if (fotoLocalUri != null) null else fotoUrlExistente,
                fotoLocalUri = fotoLocalUri,
                syncStatus = SyncStatus.PENDING_SYNC
            )
            repository.guardarEntrenamiento(item)
                .onSuccess {
                    _mensaje.value = if (idExistente == null) {
                        "Entrenamiento registrado correctamente"
                    } else {
                        "Entrenamiento actualizado"
                    }
                }
                .onFailure { _mensaje.value = "Error al guardar: ${it.localizedMessage}" }
        }
    }

    fun eliminar(id: String) {
        viewModelScope.launch {
            repository.eliminarEntrenamiento(id)
                .onSuccess { _mensaje.value = "Entrenamiento eliminado" }
                .onFailure { _mensaje.value = "Error al eliminar: ${it.localizedMessage}" }
        }
    }

    fun sincronizar() {
        viewModelScope.launch {
            repository.sincronizarConNube(userId)
                .onSuccess { _mensaje.value = "Datos sincronizados ($it cambios)" }
                .onFailure { _mensaje.value = it.localizedMessage ?: "Modo sin conexion" }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}