package com.jeyssonperez.fittrackgym.ui.ejercicios

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jeyssonperez.fittrackgym.databinding.ItemEjercicioBinding
import com.jeyssonperez.fittrackgym.domain.model.EjercicioRemoto

class EjercicioAdapter(
    private val onUsarEjercicio: (EjercicioRemoto) -> Unit
) : ListAdapter<EjercicioRemoto, EjercicioAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEjercicioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemEjercicioBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: EjercicioRemoto) {
            binding.txtEjercicioNombre.text = item.nombre
            binding.txtEjercicioCategoria.text = "Categoria: ${item.categoria}"
            binding.txtEjercicioDescripcion.text = item.descripcion
            binding.btnUsarEnRutina.setOnClickListener { onUsarEjercicio(item) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<EjercicioRemoto>() {
        override fun areItemsTheSame(oldItem: EjercicioRemoto, newItem: EjercicioRemoto) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: EjercicioRemoto, newItem: EjercicioRemoto) = oldItem == newItem
    }
}
