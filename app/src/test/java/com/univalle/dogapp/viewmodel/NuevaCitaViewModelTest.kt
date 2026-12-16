package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.CitaFirestoreRepository
import com.univalle.dogapp.repository.DogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

/** Prueba la HU 3.0 sin conectarse a Firestore ni a dog.ceo. */
@OptIn(ExperimentalCoroutinesApi::class)
class NuevaCitaViewModelTest {
    @get:Rule
    val liveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    // Mockito sustituye los repositorios reales para simular sus respuestas.
    private val citaRepository = Mockito.mock(CitaFirestoreRepository::class.java)
    private val dogRepository = Mockito.mock(DogRepository::class.java)

    private val cita = CitaFirestore(
        nombre = "Toby",
        raza = "akita",
        propietario = "Ana",
        telefono = "3001234567",
        sintoma = "No come"
    )

    @Before
    fun preparar() {
        // viewModelScope usa Main; se reemplaza por un dispatcher controlable.
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun restaurar() {
        Dispatchers.resetMain()
    }

    @Test
    fun guardarCitaExitosoPublicaTrueYUsaLaImagenDeLaRaza() = runTest(dispatcher) {
        val imagen = "https://images.dog.ceo/breeds/akita/toby.jpg"
        val esperada = cita.copy(imagenUrl = imagen)
        Mockito.`when`(dogRepository.obtenerImagen("akita")).thenReturn(imagen)
        Mockito.`when`(citaRepository.insertar(esperada)).thenReturn(esperada)

        val viewModel = NuevaCitaViewModel(citaRepository, dogRepository)
        viewModel.guardarCita(cita.nombre, cita.raza, cita.propietario, cita.telefono, cita.sintoma)
        advanceUntilIdle()

        assertEquals(true, viewModel.guardado.value)
        // La cita que llega al repositorio lleva la foto de la raza elegida.
        Mockito.verify(citaRepository).insertar(esperada)
    }

    @Test
    fun guardarCitaConErrorPublicaFalse() = runTest(dispatcher) {
        val imagen = "https://images.dog.ceo/breeds/akita/toby.jpg"
        val esperada = cita.copy(imagenUrl = imagen)
        Mockito.`when`(dogRepository.obtenerImagen("akita")).thenReturn(imagen)
        Mockito.`when`(citaRepository.insertar(esperada)).thenThrow(IllegalStateException("Sin permiso"))

        val viewModel = NuevaCitaViewModel(citaRepository, dogRepository)
        viewModel.guardarCita(cita.nombre, cita.raza, cita.propietario, cita.telefono, cita.sintoma)
        advanceUntilIdle()

        assertEquals(false, viewModel.guardado.value)
    }

    @Test
    fun guardarCitaSinImagenDeLaRazaUsaUnaAleatoria() = runTest(dispatcher) {
        val aleatoria = "https://images.dog.ceo/breeds/mixed/random.jpg"
        val esperada = cita.copy(imagenUrl = aleatoria)
        Mockito.`when`(dogRepository.obtenerImagen("akita")).thenThrow(IllegalStateException())
        Mockito.`when`(dogRepository.imagenAleatoria()).thenReturn(aleatoria)
        Mockito.`when`(citaRepository.insertar(esperada)).thenReturn(esperada)

        val viewModel = NuevaCitaViewModel(citaRepository, dogRepository)
        viewModel.guardarCita(cita.nombre, cita.raza, cita.propietario, cita.telefono, cita.sintoma)
        advanceUntilIdle()

        assertEquals(true, viewModel.guardado.value)
        Mockito.verify(citaRepository).insertar(esperada)
    }

    @Test
    fun cargarRazasPublicaLaListaYReiniciarLimpiaElEstado() = runTest(dispatcher) {
        val razas = listOf("akita", "boxer")
        Mockito.`when`(dogRepository.listarRazas()).thenReturn(razas)

        val viewModel = NuevaCitaViewModel(citaRepository, dogRepository)
        viewModel.cargarRazas()
        advanceUntilIdle()

        assertEquals(razas, viewModel.razas.value)

        viewModel.reiniciarGuardado()
        assertNull(viewModel.guardado.value)
    }
}
