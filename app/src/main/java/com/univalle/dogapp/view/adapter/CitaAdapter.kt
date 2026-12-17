package com.univalle.dogapp.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.univalle.dogapp.databinding.ItemCitaBinding
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.view.viewholder.CitaViewHolder

/**
 * HU 2.0 - Criterio 3: cada cita se pinta como una tarjeta con imagen circular,
 * nombre, síntoma y turno numérico. El id del documento solo se usa para navegar.
 *
 * ListAdapter + DiffUtil solo vuelven a pintar los elementos que cambiaron
 * cuando Firestore emite una lista nueva.
 */
class CitaAdapter(
    private val onCitaClick: (CitaFirestore) -> Unit
) : ListAdapter<CitaFirestore, CitaViewHolder>(DIFF_CALLBACK) {

    /** Crea la vista de una tarjeta inflando item_cita.xml con ViewBinding. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val binding = ItemCitaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CitaViewHolder(binding)
    }

    /** Pide al ViewHolder que pinte la cita de la posición y escuche el clic. */
    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        holder.bind(getItem(position), onCitaClick)
    }

    private companion object {
        // DiffUtil compara por id (mismo documento) y por contenido (si cambió algún dato).
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CitaFirestore>() {
            override fun areItemsTheSame(oldItem: CitaFirestore, newItem: CitaFirestore): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: CitaFirestore, newItem: CitaFirestore): Boolean =
                oldItem == newItem
        }
    }
}
