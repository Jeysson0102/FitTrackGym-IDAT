package com.jeyssonperez.fittrackgym.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeyssonperez.fittrackgym.domain.repository.AuthRepository
import com.jeyssonperez.fittrackgym.domain.repository.CatalogoRepository
import com.jeyssonperez.fittrackgym.domain.repository.EntrenamientoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeUiModel(
    val saludo: String = "Hola",
    val nombreUsuario: String = "Entrenador",
    val totalEntrenamientos: Int = 0,
    val pendientesSync: Int = 0,
    val volumenTotalKg: Int = 0,
    val minutosTotales: Int = 0,
    val mensajeClima: String = "Selecciona una sede para ver el clima actual",
    val cargandoClima: Boolean = false
)

class HomeViewModel(
    private val authRepository: AuthRepository,
    private val entrenamientoRepository: EntrenamientoRepository,
    private val catalogoRepository: CatalogoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(HomeUiModel(saludo = obtenerSaludoSegunHora()))
    val estado: StateFlow<HomeUiModel> = _estado.asStateFlow()

    private val _mensajeEvento = MutableStateFlow<String?>(null)
    val mensajeEvento: StateFlow<String?> = _mensajeEvento.asStateFlow()

    init {
        cargarDatosIniciales()
    }

    private fun obtenerSaludoSegunHora(): String {
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hora) {
            in 5..11 -> "Buenos dias"
            in 12..18 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }

    private fun cargarDatosIniciales() {
        val user = authRepository.getUsuarioActual() ?: return
        viewModelScope.launch {
            val perfil = authRepository.obtenerPerfilCompleto()
            _estado.value = _estado.value.copy(nombreUsuario = perfil?.nombre ?: "Entrenador")
        }
        viewModelScope.launch {
            entrenamientoRepository.observarEntrenamientos(user.uid).collect { lista ->
                val volumen = lista.sumOf { (it.series * it.repeticiones * it.pesoKg).toInt() }
                val minutos = lista.sumOf { it.duracionMin }
                _estado.value = _estado.value.copy(
                    totalEntrenamientos = lista.size,
                    volumenTotalKg = volumen,
                    minutosTotales = minutos
                )
            }
        }
        viewModelScope.launch {
            entrenamientoRepository.observarPendientesSync(user.uid).collect { pendientes ->
                _estado.value = _estado.value.copy(pendientesSync = pendientes)
            }
        }
    }

    fun consultarClima(ciudad: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                cargandoClima = true,
                mensajeClima = "Consultando clima de $ciudad..."
            )
            catalogoRepository.consultarClimaSede(ciudad, lat, lon)
                .onSuccess { msg ->
                    _estado.value = _estado.value.copy(cargandoClima = false, mensajeClima = msg)
                }
                .onFailure {
                    _estado.value = _estado.value.copy(
                        cargandoClima = false,
                        mensajeClima = "No se pudo obtener el clima. Verifica tu conexion."
                    )
                }
        }
    }

    fun sincronizarAhora() {
        val user = authRepository.getUsuarioActual() ?: return
        viewModelScope.launch {
            entrenamientoRepository.sincronizarConNube(user.uid)
                .onSuccess { count ->
                    _mensajeEvento.value = "Datos actualizados ($count registros respaldados)"
                }
                .onFailure {
                    _mensajeEvento.value = "Sin conexion. Se respaldara al recuperar internet."
                }
        }
    }

    fun limpiarMensaje() {
        _mensajeEvento.value = null
    }
}