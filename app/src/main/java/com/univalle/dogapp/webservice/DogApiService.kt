package com.univalle.dogapp.webservice

import com.univalle.dogapp.model.ImagenResponse
import com.univalle.dogapp.model.RazasResponse
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Endpoints de la API dog.ceo declarados para Retrofit.
 *
 * Los métodos son suspend para llamarse desde corrutinas sin bloquear la interfaz.
 */
interface DogApiService {
    /** Lista todas las razas disponibles (GET breeds/list/all). */
    @GET("breeds/list/all")
    suspend fun listarRazas(): RazasResponse

    /** URL de una imagen aleatoria de la raza indicada (GET breed/{raza}/images/random). */
    @GET("breed/{raza}/images/random")
    suspend fun obtenerImagen(@Path("raza") raza: String): ImagenResponse

    /** URL de una imagen aleatoria de cualquier raza (GET breeds/image/random). */
    @GET("breeds/image/random")
    suspend fun imagenAleatoria(): ImagenResponse
}
