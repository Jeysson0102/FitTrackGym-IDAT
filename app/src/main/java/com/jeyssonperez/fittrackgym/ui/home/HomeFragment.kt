package com.jeyssonperez.fittrackgym.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.databinding.FragmentHomeBinding
import com.jeyssonperez.fittrackgym.ui.main.MainActivity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        (requireActivity().application as FitTrackApp).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnConsultarClimaHuaraz.setOnClickListener {
            viewModel.consultarClima("Huaraz", -9.5261, -77.5288)
        }
        binding.btnConsultarClimaLima.setOnClickListener {
            viewModel.consultarClima("Lima", -12.0464, -77.0428)
        }
        binding.btnIrEntrenamientos.setOnClickListener {
            (activity as? MainActivity)?.navegarAEntrenamientos()
        }
        binding.btnForzarSync.setOnClickListener {
            viewModel.sincronizarAhora()
        }

        val numFormat = NumberFormat.getIntegerInstance(Locale("es", "PE"))

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.estado.collect { ui ->
                        binding.txtSaludo.text = "${ui.saludo}, ${ui.nombreUsuario}"
                        binding.txtTotalEntrenamientos.text = ui.totalEntrenamientos.toString()
                        binding.txtPendientesSync.text = ui.pendientesSync.toString()
                        binding.txtVolumenTotal.text = "${numFormat.format(ui.volumenTotalKg)} kg"
                        binding.txtMinutosTotales.text = "${ui.minutosTotales} min"
                        binding.txtClimaResultado.text = ui.mensajeClima
                        binding.btnConsultarClimaHuaraz.isEnabled = !ui.cargandoClima
                        binding.btnConsultarClimaLima.isEnabled = !ui.cargandoClima
                    }
                }
                launch {
                    viewModel.mensajeEvento.collect { msg ->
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