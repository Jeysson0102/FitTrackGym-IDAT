package com.jeyssonperez.fittrackgym.ui.ejercicios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.databinding.FragmentEjerciciosBinding
import com.jeyssonperez.fittrackgym.domain.model.UiState
import kotlinx.coroutines.launch

class EjerciciosFragment : Fragment() {

    private var _binding: FragmentEjerciciosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EjerciciosViewModel by viewModels {
        (requireActivity().application as FitTrackApp).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEjerciciosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = EjercicioAdapter { ejercicio ->
            viewModel.guardarComoEntrenamiento(ejercicio)
        }
        binding.rvEjercicios.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEjercicios.adapter = adapter

        binding.txtBuscarEjercicio.doAfterTextChanged { texto ->
            viewModel.actualizarBusqueda(texto?.toString().orEmpty())
        }

        binding.btnRecargarApi.setOnClickListener {
            viewModel.cargarEjercicios(forzarRemoto = true)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.estado.collect { ui ->
                        when (ui) {
                            is UiState.Loading -> {
                                binding.progressEjercicios.visibility = View.VISIBLE
                                binding.txtErrorEjercicios.visibility = View.GONE
                            }
                            is UiState.Success -> {
                                binding.progressEjercicios.visibility = View.GONE
                                binding.txtErrorEjercicios.visibility = View.GONE
                                adapter.submitList(ui.data)
                            }
                            is UiState.Error -> {
                                binding.progressEjercicios.visibility = View.GONE
                                binding.txtErrorEjercicios.visibility = View.VISIBLE
                                binding.txtErrorEjercicios.text = ui.message
                            }
                            UiState.Idle -> Unit
                        }
                    }
                }
                launch {
                    viewModel.mensaje.collect { msg ->
                        if (msg != null) {
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                            viewModel.limpiarMensaje()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}