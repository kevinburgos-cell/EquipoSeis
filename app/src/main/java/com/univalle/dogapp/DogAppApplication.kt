package com.univalle.dogapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de la aplicación para Hilt.
 *
 * @HiltAndroidApp genera el contenedor de dependencias del SingletonComponent,
 * que provee FirebaseAuth, FirebaseFirestore y DogApiService (ver di/DataModule.kt).
 */
@HiltAndroidApp
class DogAppApplication : Application()
