package com.jeyssonperez.fittrackgym.ui.ejercicios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeyssonperez.fittrackgym.domain.model.EjercicioRemoto
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import com.jeyssonperez.fittrackgym.domain.model.SyncStatus
import com.jeyssonperez.fittrackgym.domain.model.UiState
import com.jeyssonperez.fittrackgym.domain.repository.AuthRepository
import com.jeyssonperez.fittrackgym.domain.repository.CatalogoRepository
import com.jeyssonperez.fittrackgym.domain.repository.EntrenamientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class EjerciciosViewModel(
    private val catalogoRepository: CatalogoRepository,
    private val authRepository: AuthRepository,
    private val entrenamientoRepository: EntrenamientoRepository
) : ViewModel() {

    private var listaCompleta: List<EjercicioRemoto> = emptyList()
    private var textoBusqueda: String = ""

    private val _estado = MutableStateFlow<UiState<List<EjercicioRemoto>>>(UiState.Loading)
    val estado: StateFlow<UiState<List<EjercicioRemoto>>> = _estado.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargarEjercicios(forzarRemoto = false)
    }

    fun cargarEjercicios(forzarRemoto: Boolean) {
        viewModelScope.launch {
            _estado.value = UiState.Loading
            catalogoRepository.obtenerEjercicios(forzarRemoto)
                .onSuccess { lista ->
                    listaCompleta = lista
                    aplicarFiltro()
                }
                .onFailure { err ->
                    _estado.value = UiState.Error(
                        "No se pudo conectar al API REST: ${err.localizedMessage ?: "verifica tu conexion"}"
                    )
                }
        }
    }

    fun actualizarBusqueda(query: String) {
        textoBusqueda = query
        if (listaCompleta.isNotEmpty()) {
            aplicarFiltro()
        }
    }

    private fun aplicarFiltro() {
        val filtrados = if (textoBusqueda.isBlank()) {
            listaCompleta
        } else {
            listaCompleta.filter {
                it.nombre.contains(textoBusqueda, ignoreCase = true) ||
                        it.categoria.contains(textoBusqueda, ignoreCase = true)
            }
        }
        _estado.value = UiState.Success(filtrados)
    }

    fun guardarComoEntrenamiento(ejercicio: EjercicioRemoto) {
        val user = authRepository.getUsuarioActual() ?: return
        viewModelScope.launch {
            val nuevo = Entrenamiento(
                id = UUID.randomUUID().toString(),
                userId = user.uid,
                clienteNombre = "Cliente Asignado",
                tituloRutina = ejercicio.nombre,
                grupoMuscular = ejercicio.categoria,
                series = 4,
                repeticiones = 12,
                pesoKg = 20.0,
                duracionMin = 30,
                observaciones = ejercicio.descripcion.take(180),
                syncStatus = SyncStatus.PENDING_SYNC
            )
            entrenamientoRepository.guardarEntrenamiento(nuevo)
                .onSuccess { _mensaje.value = "'${ejercicio.nombre}' guardado en tus entrenamientos" }
                .onFailure { _mensaje.value = "Error al guardar ejercicio" }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}