package com.univalle.dogapp.view.adapter

import com.univalle.dogapp.view.viewholder.CitaViewHolder
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.univalle.dogapp.model.Cita
import com.univalle.dogapp.databinding.ItemCitaBinding

/**
 * HU 2.0 - Criterio 3: cada cita se pinta como una tarjeta con imagen circular,
 * nombre, síntoma y turno (id autogenerado por Room).
 */
class CitaAdapter(
    private val onCitaClick: (Cita) -> Unit
) : ListAdapter<Cita, CitaViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val binding = ItemCitaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CitaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        holder.bind(getItem(position), onCitaClick)
    }

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Cita>() {
            override fun areItemsTheSame(oldItem: Cita, newItem: Cita): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Cita, newItem: Cita): Boolean =
                oldItem == newItem
        }
    }
}
