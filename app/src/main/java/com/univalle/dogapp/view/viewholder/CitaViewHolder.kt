package com.univalle.dogapp.view.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.ItemCitaBinding
import com.univalle.dogapp.model.CitaFirestore

class CitaViewHolder(
    private val binding: ItemCitaBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(cita: CitaFirestore, onCitaClick: (CitaFirestore) -> Unit) {
        val context = binding.root.context
        binding.tvNombre.text = cita.nombre
        binding.tvSintoma.text = cita.sintoma
        // Criterio 3: se muestra el turno numérico, no el id del documento.
        binding.tvTurno.text = context.getString(R.string.home_turno, cita.turno)
        binding.ivMascota.contentDescription =
            context.getString(R.string.home_foto_mascota, cita.nombre)

        Glide.with(binding.ivMascota)
            .load(cita.imagenUrl)
            .placeholder(R.drawable.dog_head)
            .error(R.drawable.dog_head)
            .centerCrop()
            .into(binding.ivMascota)

        binding.root.setOnClickListener { onCitaClick(cita) }
    }
}
