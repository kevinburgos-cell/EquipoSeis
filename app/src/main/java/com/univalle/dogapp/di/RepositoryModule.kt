package com.univalle.dogapp.di

import com.univalle.dogapp.repository.CitaFirestoreRepository
import com.univalle.dogapp.repository.firestore.CitaRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Conecta la interfaz de Nueva Cita con su implementación real en Firestore. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCitaRepository(
        implementation: CitaFirestoreRepository
    ): CitaRepository
}
