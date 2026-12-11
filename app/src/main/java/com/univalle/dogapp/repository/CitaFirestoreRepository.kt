package com.univalle.dogapp.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.firestore.CitaRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/** Punto de acceso a Firestore para los ViewModels de citas. Trabaja con la agenda de la sesión actual. */
class CitaFirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : CitaRepository {
    fun listarTodas(): Flow<List<CitaFirestore>> =
        usuario().collection("citas").orderBy("turno").snapshots().map { consulta ->
            consulta.toObjects(CitaFirestore::class.java)
        }

    suspend fun obtenerPorId(id: String): CitaFirestore? =
        usuario().collection("citas").document(id).get().await()
            .toObject(CitaFirestore::class.java)

    override suspend fun insertar(cita: CitaFirestore): CitaFirestore {
        val usuario = usuario()
        val documento = usuario.collection("citas").document()
        val contador = usuario.collection("agenda").document("contador")

        // La cita y su turno se guardan juntos, incluso si hay dos altas simultáneas.
        return firestore.runTransaction { transaccion ->
            val turno = (transaccion.get(contador).getLong("ultimoTurno") ?: 0) + 1
            val nueva = cita.copy(id = documento.id, turno = turno)
            transaccion.set(documento, nueva)
            transaccion.set(contador, mapOf("ultimoTurno" to turno, "citaId" to documento.id))
            nueva
        }.await()
    }

    suspend fun actualizar(cita: CitaFirestore) {
        // Solo cambia los campos del formulario de edición; conserva turno y síntoma.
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

    suspend fun eliminar(id: String) {
        usuario().collection("citas").document(id).delete().await()
    }

    private fun usuario() = firestore.collection("usuarios")
        .document(checkNotNull(auth.currentUser?.uid) { "Se requiere una sesión iniciada" })
}
