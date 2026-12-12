package com.jeyssonperez.fittrackgym.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jeyssonperez.fittrackgym.ui.auth.AuthViewModel
import com.jeyssonperez.fittrackgym.ui.contacto.ContactosViewModel
import com.jeyssonperez.fittrackgym.ui.ejercicios.EjerciciosViewModel
import com.jeyssonperez.fittrackgym.ui.entrenamientos.EntrenamientosViewModel
import com.jeyssonperez.fittrackgym.ui.home.HomeViewModel

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(
                    container.authRepository,
                    container.entrenamientoRepository,
                    container.catalogoRepository
                ) as T
            modelClass.isAssignableFrom(EntrenamientosViewModel::class.java) ->
                EntrenamientosViewModel(container.authRepository, container.entrenamientoRepository) as T
            modelClass.isAssignableFrom(EjerciciosViewModel::class.java) ->
                EjerciciosViewModel(
                    container.catalogoRepository,
                    container.authRepository,
                    container.entrenamientoRepository
                ) as T
            modelClass.isAssignableFrom(ContactosViewModel::class.java) ->
                ContactosViewModel(container.authRepository, container.contactoRepository) as T
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
