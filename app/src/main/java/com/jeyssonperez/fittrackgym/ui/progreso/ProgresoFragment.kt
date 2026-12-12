package com.jeyssonperez.fittrackgym.ui.progreso

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.databinding.FragmentProgresoBinding
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import com.jeyssonperez.fittrackgym.ui.entrenamientos.EntrenamientosViewModel
import kotlinx.coroutines.launch

class ProgresoFragment : Fragment() {

    private var _binding: FragmentProgresoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EntrenamientosViewModel by viewModels {
        (requireActivity().application as FitTrackApp).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgresoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ProgresoAdapter { item -> mostrarFotoAmpliada(item) }
        binding.rvProgreso.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProgreso.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.entrenamientos.collect { todos ->
                    val conFoto = todos.filter {
                        !it.fotoProgresoUrl.isNullOrBlank() || !it.fotoLocalUri.isNullOrBlank()
                    }
                    adapter.submitList(conFoto)
                    binding.txtContadorFotos.text =
                        "${conFoto.size} evidencia(s) registrada(s) • Toca una foto para ampliar"
                    binding.txtEmptyProgreso.visibility = if (conFoto.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun mostrarFotoAmpliada(item: Entrenamiento) {
        val imagen = item.fotoProgresoUrl ?: item.fotoLocalUri ?: return
        val imageView = ImageView(requireContext()).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(24, 24, 24, 8)
        }
        Glide.with(this).load(imagen).into(imageView)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("${item.clienteNombre} — ${item.tituloRutina}")
            .setMessage(item.observaciones.ifBlank { "Evidencia de progreso fisico." })
            .setView(imageView)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}