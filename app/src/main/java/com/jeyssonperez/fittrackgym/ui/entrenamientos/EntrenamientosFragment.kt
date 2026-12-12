package com.jeyssonperez.fittrackgym.ui.entrenamientos

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jeyssonperez.fittrackgym.FitTrackApp
import com.jeyssonperez.fittrackgym.R
import com.jeyssonperez.fittrackgym.databinding.DialogEntrenamientoFormBinding
import com.jeyssonperez.fittrackgym.databinding.FragmentEntrenamientosBinding
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import kotlinx.coroutines.launch
import java.io.File

class EntrenamientosFragment : Fragment() {

    private var _binding: FragmentEntrenamientosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EntrenamientosViewModel by viewModels {
        (requireActivity().application as FitTrackApp).viewModelFactory
    }

    private lateinit var adapter: EntrenamientoAdapter
    private var fotoSeleccionadaUri: Uri? = null
    private var fotoCamaraTempUri: Uri? = null
    private var previewActual: ImageView? = null

    private val selectorGaleria = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            mostrarFotoEnPreview(uri)
        }
    }

    private val lanzadorCamara = registerForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        if (exito && fotoCamaraTempUri != null) {
            mostrarFotoEnPreview(fotoCamaraTempUri!!)
        }
    }

    private val permisoCamara = registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            abrirCamara()
        } else {
            Toast.makeText(requireContext(), "Permiso de camara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntrenamientosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = EntrenamientoAdapter(
            onEditar = { item -> mostrarFormulario(item) },
            onEliminar = { item -> confirmarEliminacion(item) }
        )

        binding.rvEntrenamientos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEntrenamientos.adapter = adapter

        binding.txtBuscarEntrenamiento.doAfterTextChanged { texto ->
            viewModel.actualizarFiltro(texto?.toString().orEmpty())
        }

        binding.chipGroupMusculos.setOnCheckedStateChangeListener { _, checkedIds ->
            val grupo = when (checkedIds.firstOrNull()) {
                R.id.chipPecho -> "Pecho"
                R.id.chipEspalda -> "Espalda"
                R.id.chipPiernas -> "Piernas"
                R.id.chipFullBody -> "Full Body"
                else -> "Todos"
            }
            viewModel.actualizarGrupoFiltro(grupo)
        }

        binding.swipeEntrenamientos.setOnRefreshListener {
            viewModel.sincronizar()
            binding.swipeEntrenamientos.isRefreshing = false
        }

        binding.fabAgregarEntrenamiento.setOnClickListener {
            mostrarFormulario(null)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.entrenamientos.collect { lista ->
                        adapter.submitList(lista)
                        binding.txtEmptyEntrenamientos.visibility =
                            if (lista.isEmpty()) View.VISIBLE else View.GONE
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

    private fun mostrarFotoEnPreview(uri: Uri) {
        fotoSeleccionadaUri = uri
        previewActual?.let { img ->
            img.visibility = View.VISIBLE
            Glide.with(this).load(uri).centerCrop().into(img)
        }
    }

    private fun mostrarOpcionesFoto() {
        val opciones = arrayOf("Tomar foto con camara", "Elegir de galeria")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Evidencia de progreso fisico")
            .setItems(opciones) { _, cual ->
                if (cual == 0) {
                    verificarPermisoYAbrirCamara()
                } else {
                    selectorGaleria.launch("image/*")
                }
            }
            .show()
    }

    private fun verificarPermisoYAbrirCamara() {
        val tienePermiso = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) {
            abrirCamara()
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    private fun abrirCamara() {
        val carpeta = File(requireContext().filesDir, "progreso_fotos").apply { mkdirs() }
        val archivo = File(carpeta, "progreso_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            archivo
        )
        fotoCamaraTempUri = uri
        lanzadorCamara.launch(uri)
    }

    private fun mostrarFormulario(existente: Entrenamiento?) {
        val formBinding = DialogEntrenamientoFormBinding.inflate(layoutInflater)
        fotoSeleccionadaUri = null
        previewActual = formBinding.imgPreviewFoto

        if (existente != null) {
            formBinding.txtFormTitulo.text = "Editar Entrenamiento"
            formBinding.etCliente.setText(existente.clienteNombre)
            formBinding.etTituloRutina.setText(existente.tituloRutina)
            formBinding.etGrupoMuscular.setText(existente.grupoMuscular)
            formBinding.etSeries.setText(existente.series.toString())
            formBinding.etRepeticiones.setText(existente.repeticiones.toString())
            formBinding.etPesoKg.setText(existente.pesoKg.toString())
            formBinding.etDuracionMin.setText(existente.duracionMin.toString())
            formBinding.etObservaciones.setText(existente.observaciones)

            val imgUrl = existente.fotoProgresoUrl ?: existente.fotoLocalUri
            if (!imgUrl.isNullOrBlank()) {
                formBinding.imgPreviewFoto.visibility = View.VISIBLE
                Glide.with(this).load(imgUrl).centerCrop().into(formBinding.imgPreviewFoto)
            }
        }

        formBinding.btnSeleccionarFoto.setOnClickListener {
            mostrarOpcionesFoto()
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(formBinding.root)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cliente = formBinding.etCliente.text.toString().trim()
                val rutina = formBinding.etTituloRutina.text.toString().trim()
                val musculo = formBinding.etGrupoMuscular.text.toString().trim()
                val series = formBinding.etSeries.text.toString().toIntOrNull()
                val reps = formBinding.etRepeticiones.text.toString().toIntOrNull()
                val peso = formBinding.etPesoKg.text.toString().toDoubleOrNull() ?: 0.0
                val duracion = formBinding.etDuracionMin.text.toString().toIntOrNull() ?: 45
                val obs = formBinding.etObservaciones.text.toString().trim()

                if (cliente.isEmpty()) {
                    formBinding.etCliente.error = "Ingrese nombre del cliente"
                    formBinding.etCliente.requestFocus()
                    return@setOnClickListener
                }
                if (rutina.isEmpty()) {
                    formBinding.etTituloRutina.error = "Ingrese nombre de rutina"
                    formBinding.etTituloRutina.requestFocus()
                    return@setOnClickListener
                }
                if (series == null || reps == null) {
                    Toast.makeText(requireContext(), "Indique series y repeticiones validas", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                viewModel.guardar(
                    idExistente = existente?.id,
                    clienteNombre = cliente,
                    tituloRutina = rutina,
                    grupoMuscular = musculo.ifBlank { "General" },
                    series = series,
                    repeticiones = reps,
                    pesoKg = peso,
                    duracionMin = duracion,
                    observaciones = obs,
                    fotoUrlExistente = existente?.fotoProgresoUrl,
                    fotoLocalUri = fotoSeleccionadaUri?.toString()
                )
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun confirmarEliminacion(item: Entrenamiento) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Eliminar entrenamiento")
            .setMessage("Deseas eliminar la rutina '${item.tituloRutina}' de ${item.clienteNombre}?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminar(item.id)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        previewActual = null
        _binding = null
    }
}