package com.jeyssonperez.fittrackgym.ui.contacto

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
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.R
import com.jeyssonperez.fittrackgym.databinding.FragmentContactosBinding
import com.jeyssonperez.fittrackgym.domain.model.UiState
import kotlinx.coroutines.launch

class ContactosFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentContactosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ContactosViewModel by viewModels {
        (requireActivity().application as FitTrackApp).viewModelFactory
    }

    private var googleMapRef: GoogleMap? = null
    private var markerHuaraz: Marker? = null
    private var markerLima: Marker? = null

    private val sedeHuaraz = LatLng(-9.5261, -77.5288)
    private val sedeLima = LatLng(-12.0672, -77.0365)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        binding.btnMapaHuaraz.setOnClickListener { enfocarSedeHuaraz() }
        binding.btnMapaLima.setOnClickListener { enfocarSedeLima() }
        binding.cmdLimpiar.setOnClickListener { limpiarFormulario() }

        binding.cmdEnviar.setOnClickListener {
            val nombres = binding.txtNombres.text.toString().trim()
            val correo = binding.txtCorreo.text.toString().trim()
            val celular = binding.txtCelular.text.toString().trim()
            val mensaje = binding.txtMensaje.text.toString().trim()

            if (nombres.isEmpty() || correo.isEmpty() || celular.length < 9 || mensaje.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Completa correctamente todos los campos (celular de 9 digitos)",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            viewModel.enviarConsulta(nombres, correo, celular, mensaje)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { ui ->
                    when (ui) {
                        is UiState.Idle -> {
                            binding.cmdEnviar.isEnabled = true
                            binding.progressContacto.visibility = View.GONE
                        }
                        is UiState.Loading -> {
                            binding.cmdEnviar.isEnabled = false
                            binding.progressContacto.visibility = View.VISIBLE
                        }
                        is UiState.Success -> {
                            binding.cmdEnviar.isEnabled = true
                            binding.progressContacto.visibility = View.GONE
                            Toast.makeText(
                                requireContext(),
                                "Consulta registrada correctamente en Firestore",
                                Toast.LENGTH_SHORT
                            ).show()
                            limpiarFormulario()
                            viewModel.reset()
                        }
                        is UiState.Error -> {
                            binding.cmdEnviar.isEnabled = true
                            binding.progressContacto.visibility = View.GONE
                            Toast.makeText(requireContext(), "Error: ${ui.message}", Toast.LENGTH_LONG).show()
                            viewModel.reset()
                        }
                    }
                }
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        googleMapRef = googleMap
        markerHuaraz = googleMap.addMarker(
            MarkerOptions()
                .position(sedeHuaraz)
                .title("FitTrack Gym - Sede Central Huaraz")
                .snippet("Av. Luzuriaga 450, Huaraz")
        )
        markerLima = googleMap.addMarker(
            MarkerOptions()
                .position(sedeLima)
                .title("FitTrack Gym - Sede Lima Centro")
                .snippet("Av. Petit Thouars 355, Lima")
        )

        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(sedeHuaraz, 15f))
        markerHuaraz?.showInfoWindow()
    }

    private fun enfocarSedeHuaraz() {
        googleMapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(sedeHuaraz, 15.5f))
        markerHuaraz?.showInfoWindow()
        binding.txtInfoSede.text = "Sede Central Huaraz: Av. Luzuriaga 450 • Lun-Sab 6:00 am - 10:00 pm"
    }

    private fun enfocarSedeLima() {
        googleMapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(sedeLima, 15.5f))
        markerLima?.showInfoWindow()
        binding.txtInfoSede.text = "Sede Lima Centro: Av. Petit Thouars 355 • Lun-Dom 5:30 am - 11:00 pm"
    }

    private fun limpiarFormulario() {
        binding.txtNombres.text?.clear()
        binding.txtCorreo.text?.clear()
        binding.txtCelular.text?.clear()
        binding.txtMensaje.text?.clear()
        binding.txtNombres.requestFocus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}