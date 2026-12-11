package com.univalle.dogapp.repository.firestore

import com.univalle.dogapp.model.CitaFirestore

/**
 * Contrato de persistencia de citas en Firestore.
 *
 * Se usa una interfaz para que NuevaCitaViewModel dependa de una abstracción
 * y los tests puedan sustituirla con Mockito. La implementación real es
 * CitaFirestoreRepository, que guarda en la colección "citas" de la agenda
 * del usuario autenticado.
 */
interface CitaRepository {

    /** Guarda la cita y devuelve la copia con el id del documento y el turno asignados. */
    suspend fun insertar(cita: CitaFirestore): CitaFirestore
}
