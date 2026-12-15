package com.univalle.dogapp.repository.firestore

import com.google.firebase.firestore.FirebaseFirestore
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.model.GuardarCitaResponse
import com.univalle.dogapp.webservice.DogApiService
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class CitaRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val apiService: DogApiService
) {
    suspend fun getBreeds(): List<String> = withContext(Dispatchers.IO) {
        try {
            apiService.listarRazas().message.keys.sorted()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun getImagen(raza: String): String = try {
        apiService.obtenerImagen(raza).message
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ""
    }

    suspend fun saveCita(cita: CitaFirestore): GuardarCitaResponse = withContext(Dispatchers.IO) {
        try {
            val raza = cita.raza.trim().lowercase()
            val imagen = getImagen(raza)
            if (imagen.isBlank()) return@withContext GuardarCitaResponse(false, "No se pudo obtener la imagen de la raza")

            val documento = firestore.collection("citas").document()
            val contador = firestore.collection("agenda").document("contador")
            firestore.runTransaction { tx ->
                val turno = (tx.get(contador).getLong("ultimoTurno") ?: 0L) + 1
                tx.set(documento, hashMapOf(
                    "nombre" to cita.nombre.trim(), "raza" to raza,
                    "propietario" to cita.propietario.trim(), "telefono" to cita.telefono,
                    "sintoma" to cita.sintoma, "imagenUrl" to imagen, "turno" to turno
                ))
                tx.set(contador, mapOf("ultimoTurno" to turno, "citaId" to documento.id))
                Unit
            }.await()
            GuardarCitaResponse(true, "Cita guardada")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            GuardarCitaResponse(false, e.localizedMessage ?: "No se pudo guardar la cita")
        }
    }
}
