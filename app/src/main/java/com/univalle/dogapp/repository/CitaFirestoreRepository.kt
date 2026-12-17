package com.univalle.dogapp.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.univalle.dogapp.model.CitaFirestore
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Punto de acceso a Firestore para los ViewModels de citas. Trabaja con la
 * colección usuarios/{uid}/citas del usuario que tenga la sesión iniciada.
 */
class CitaFirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    /**
     * Devuelve un Flow que emite la lista ordenada por turno cada vez que
     * Firestore cambia; el Home la observa en tiempo real.
     */
    fun listarTodas(): Flow<List<CitaFirestore>> =
        usuario().collection("citas").orderBy("turno").snapshots().map { consulta ->
            consulta.toObjects(CitaFirestore::class.java)
        }

    /** Busca una cita por el id de su documento; devuelve null si ya no existe. */
    suspend fun obtenerPorId(id: String): CitaFirestore? =
        usuario().collection("citas").document(id).get().await()
            .toObject(CitaFirestore::class.java)

    /**
     * Guarda la cita al final de la agenda. El turno es la posición actual
     * (1, 2, 3...) y no un contador eterno: si se borra una cita y vuelve a
     * quedar libre un turno, la siguiente cita lo toma.
     */
    suspend fun insertar(cita: CitaFirestore): CitaFirestore {
        val coleccion = usuario().collection("citas")
        // Lee las citas actuales ordenadas para calcular el siguiente turno.
        val existentes = coleccion.orderBy("turno").get().await()
            .toObjects(CitaFirestore::class.java)
        // Crea la referencia del documento nuevo para conocer su id antes de guardar.
        val documento = coleccion.document()
        val nueva = cita.copy(id = documento.id, turno = existentes.size + 1L)

        // Se renumera 1..N y se crea la nueva cita en un mismo lote atómico.
        val lote = firestore.batch()
        existentes.forEachIndexed { indice, existente ->
            if (existente.turno != indice + 1L) {
                lote.update(coleccion.document(existente.id), "turno", indice + 1L)
            }
        }
        lote.set(documento, nueva)
        lote.commit().await()
        return nueva
    }

    /**
     * Actualiza en Firestore solo los campos que edita la HU 5.0.
     * No toca turno ni síntoma, por eso se actualizan campos sueltos con update().
     */
    suspend fun actualizar(cita: CitaFirestore) {
        usuario().collection("citas").document(cita.id).update(
            mapOf(
                "nombre" to cita.nombre,
                "raza" to cita.raza,
                "propietario" to cita.propietario,
                "telefono" to cita.telefono,
                "imagenUrl" to cita.imagenUrl
            )
        ).await()
    }

    /** Elimina el documento y renumera las citas restantes para no dejar huecos en los turnos. */
    suspend fun eliminar(id: String) {
        val coleccion = usuario().collection("citas")
        coleccion.document(id).delete().await()

        // Al borrar, las demás citas recuperan los turnos 1..N sin huecos.
        val restantes = coleccion.orderBy("turno").get().await()
            .toObjects(CitaFirestore::class.java)
        val lote = firestore.batch()
        var hayCambios = false
        restantes.forEachIndexed { indice, cita ->
            if (cita.turno != indice + 1L) {
                lote.update(coleccion.document(cita.id), "turno", indice + 1L)
                hayCambios = true
            }
        }
        // Solo abre un lote si de verdad hay turnos que corregir.
        if (hayCambios) lote.commit().await()
    }

    /**
     * Referencia al documento del usuario autenticado (usuarios/{uid}).
     * Si no hay sesión, checkNotNull lanza una excepción clara.
     */
    private fun usuario() = firestore.collection("usuarios")
        .document(checkNotNull(auth.currentUser?.uid) { "Se requiere una sesión iniciada" })
}
