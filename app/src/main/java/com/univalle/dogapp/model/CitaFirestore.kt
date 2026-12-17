package com.univalle.dogapp.model

import com.google.firebase.firestore.DocumentId

/**
 * Datos de una cita remota: el ID identifica el documento y el turno se muestra al usuario.
 *
 * Cada objeto equivale a un documento de la colección usuarios/{uid}/citas en Firestore.
 */
data class CitaFirestore(
    // @DocumentId obtiene el id del documento; no se guarda como campo dentro del documento.
    @DocumentId val id: String = "",
    // Posición visible en el Home (1..N); se renumera al eliminar una cita.
    val turno: Long = 0,
    val nombre: String = "",
    val raza: String = "",
    val propietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    // URL de la foto obtenida desde dog.ceo y cargada con Glide.
    val imagenUrl: String = ""
)
