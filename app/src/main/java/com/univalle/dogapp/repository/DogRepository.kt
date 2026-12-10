package com.univalle.dogapp.repository

import com.univalle.dogapp.webservice.DogApiService
import javax.inject.Inject

/**
 * Acceso a la API de dog.ceo (Retrofit).
 *
 * Separa las consultas de razas e imágenes del repositorio de citas, para que
 * Nueva Cita y Editar Cita no dependan de Room cuando se elimine.
 * Hilt sabe crear DogApiService porque está declarado en di/DataModule.
 */
class DogRepository @Inject constructor(
    private val dogApi: DogApiService
) {
    /** Nombres de todas las razas, ordenados alfabéticamente (breeds/list/all). */
    suspend fun listarRazas(): List<String> =
        dogApi.listarRazas().message.keys.sorted()

    /** URL de una imagen aleatoria de la raza indicada (breed/{raza}/images/random). */
    suspend fun obtenerImagen(raza: String): String =
        dogApi.obtenerImagen(raza).message

    /** URL de una imagen aleatoria de cualquier raza (breeds/image/random). */
    suspend fun imagenAleatoria(): String =
        dogApi.imagenAleatoria().message
}
