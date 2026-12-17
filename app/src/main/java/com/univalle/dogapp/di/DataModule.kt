package com.univalle.dogapp.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.univalle.dogapp.BuildConfig
import com.univalle.dogapp.webservice.DogApiService
import com.univalle.dogapp.utils.Constants.DOG_API_BASE_URL
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Módulo de Hilt (Dagger) con las dependencias compartidas de toda la app.
 *
 * @InstallIn(SingletonComponent::class) indica que las instancias viven mientras
 * viva la aplicación; @Singleton evita crear una conexión nueva por cada uso.
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    /** Entrega la misma instancia de Firebase Authentication a los repositorios. */
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    /** Entrega la misma instancia de Firebase Firestore (base de datos en la nube). */
    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    /**
     * Construye Retrofit para la API de dog.ceo y devuelve la interfaz DogApiService.
     * El interceptor de OkHttp registra las peticiones solo en compilación debug.
     */
    @Provides
    @Singleton
    fun provideDogApi(): DogApiService {
        // Muestra las peticiones HTTP en Logcat cuando la app es debug.
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        val client = OkHttpClient.Builder().addInterceptor(logging).build()

        // Gson convierte automáticamente las respuestas JSON en RazasResponse/ImagenResponse.
        return Retrofit.Builder()
            .baseUrl(DOG_API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DogApiService::class.java)
    }
}
