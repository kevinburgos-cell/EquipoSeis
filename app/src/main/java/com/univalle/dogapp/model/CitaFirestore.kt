package com.univalle.dogapp.model

import com.google.firebase.firestore.DocumentId

/** Datos de una cita remota: el ID identifica el documento y el turno se muestra al usuario. */
data class CitaFirestore(
    @DocumentId val id: String = "",
    val turno: Long = 0,
    val nombre: String = "",
    val raza: String = "",
    val propietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagenUrl: String = ""
)
