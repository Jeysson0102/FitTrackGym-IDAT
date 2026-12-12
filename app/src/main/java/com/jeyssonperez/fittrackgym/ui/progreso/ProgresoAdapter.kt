package com.jeyssonperez.fittrackgym.ui.progreso

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.jeyssonperez.fittrackgym.databinding.ItemProgresoBinding
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProgresoAdapter(
    private val onClickFoto: (Entrenamiento) -> Unit
) : ListAdapter<Entrenamiento, ProgresoAdapter.ViewHolder>(DiffCallback) {

    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProgresoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemProgresoBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Entrenamiento) {
            val imagen = item.fotoProgresoUrl ?: item.fotoLocalUri
            Glide.with(binding.root.context).load(imagen).centerCrop().into(binding.imgFotoProgreso)
            val peso = if (item.pesoKg % 1.0 == 0.0) "${item.pesoKg.toInt()} kg" else "${item.pesoKg} kg"
            binding.txtProgresoMusculo.text = "${item.grupoMuscular} • ${item.series}x${item.repeticiones} • $peso"
            binding.txtProgresoCliente.text = "${item.clienteNombre} — ${item.tituloRutina}"
            binding.txtProgresoObs.text = item.observaciones.ifBlank { "Evidencia fotografica registrada." }
            binding.txtProgresoFecha.text = formatoFecha.format(Date(item.fechaRegistro))

            binding.root.setOnClickListener { onClickFoto(item) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Entrenamiento>() {
        override fun areItemsTheSame(oldItem: Entrenamiento, newItem: Entrenamiento) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Entrenamiento, newItem: Entrenamiento) = oldItem == newItem
    }
}