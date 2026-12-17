package com.univalle.dogapp.view.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.ItemCitaBinding
import com.univalle.dogapp.model.CitaFirestore

/**
 * HU 2.0 - Pinta una tarjeta de cita en el RecyclerView del Home.
 * Recibe por constructor el ItemCitaBinding generado por ViewBinding.
 */
class CitaViewHolder(
    private val binding: ItemCitaBinding
) : RecyclerView.ViewHolder(binding.root) {

    /** Coloca los datos de la cita en la tarjeta y registra el clic para abrir el Detalle. */
    fun bind(cita: CitaFirestore, onCitaClick: (CitaFirestore) -> Unit) {
        val context = binding.root.context
        binding.tvNombre.text = cita.nombre
        binding.tvSintoma.text = cita.sintoma
        // Criterio 3: se muestra el turno numérico, no el id del documento.
        binding.tvTurno.text = context.getString(R.string.home_turno, cita.turno)
        // Texto para lectores de pantalla que describe la foto de la mascota.
        binding.ivMascota.contentDescription =
            context.getString(R.string.home_foto_mascota, cita.nombre)

        // Glide descarga la imagen desde dog.ceo y la recorta en círculo; si falla usa el perro local.
        Glide.with(binding.ivMascota)
            .load(cita.imagenUrl)
            .placeholder(R.drawable.dog_head)
            .error(R.drawable.dog_head)
            .centerCrop()
            .into(binding.ivMascota)

        // Al tocar la tarjeta, el Fragment navega al Detalle con el id del documento.
        binding.root.setOnClickListener { onCitaClick(cita) }
    }
}
