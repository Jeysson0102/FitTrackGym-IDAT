package com.jeyssonperez.fittrackgym.ui.entrenamientos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.jeyssonperez.fittrackgym.R
import com.jeyssonperez.fittrackgym.databinding.ItemEntrenamientoBinding
import com.jeyssonperez.fittrackgym.domain.model.Entrenamiento
import com.jeyssonperez.fittrackgym.domain.model.SyncStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EntrenamientoAdapter(
    private val onEditar: (Entrenamiento) -> Unit,
    private val onEliminar: (Entrenamiento) -> Unit
) : ListAdapter<Entrenamiento, EntrenamientoAdapter.ViewHolder>(DiffCallback) {

    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEntrenamientoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemEntrenamientoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Entrenamiento) {
            val ctx = binding.root.context
            binding.txtItemMusculo.text = item.grupoMuscular
            binding.txtItemTitulo.text = item.tituloRutina
            binding.txtItemCliente.text = "Cliente: ${item.clienteNombre}"

            binding.txtItemSeriesReps.text = "${item.series} x ${item.repeticiones}"
            val pesoTexto = if (item.pesoKg % 1.0 == 0.0) "${item.pesoKg.toInt()} kg" else "${item.pesoKg} kg"
            binding.txtItemPeso.text = pesoTexto
            binding.txtItemDuracion.text = "${item.duracionMin} min"

            binding.txtItemObservaciones.text =
                item.observaciones.ifBlank { "Sin observaciones adicionales." }
            binding.txtItemFecha.text = formatoFecha.format(Date(item.fechaRegistro))

            if (item.syncStatus == SyncStatus.SYNCED) {
                binding.txtItemSyncBadge.text = "En la nube"
                binding.txtItemSyncBadge.setBackgroundResource(R.drawable.bg_badge_synced)
                binding.txtItemSyncBadge.setTextColor(ContextCompat.getColor(ctx, R.color.success))
            } else {
                binding.txtItemSyncBadge.text = "Pendiente Sync"
                binding.txtItemSyncBadge.setBackgroundResource(R.drawable.bg_badge_pending)
                binding.txtItemSyncBadge.setTextColor(ContextCompat.getColor(ctx, R.color.warning))
            }

            val imagen = item.fotoProgresoUrl ?: item.fotoLocalUri
            if (!imagen.isNullOrBlank()) {
                binding.cardImgProgreso.visibility = View.VISIBLE
                Glide.with(ctx).load(imagen).centerCrop().into(binding.imgItemProgreso)
            } else {
                binding.cardImgProgreso.visibility = View.GONE
            }

            binding.btnEditarItem.setOnClickListener { onEditar(item) }
            binding.btnEliminarItem.setOnClickListener { onEliminar(item) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Entrenamiento>() {
        override fun areItemsTheSame(oldItem: Entrenamiento, newItem: Entrenamiento): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Entrenamiento, newItem: Entrenamiento): Boolean =
            oldItem == newItem
    }
}