package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.CitaFirestoreRepository
import com.univalle.dogapp.repository.DogRepository
import com.univalle.dogapp.viewmodel.EditarCitaViewModel.Resultado
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

/** Prueba el EditarCitaViewModel (HU 5.0) sin conectarse a Firestore ni a dog.ceo. */
@OptIn(ExperimentalCoroutinesApi::class)
class EditarCitaViewModelTest {

    // Hace que LiveData publique sus valores en el hilo de la prueba.
    @get:Rule
    val liveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    // Mockito crea repositorios falsos: decidimos qué responden y verificamos cómo se usan.
    private val citaRepository = Mockito.mock(CitaFirestoreRepository::class.java)
    private val dogRepository = Mockito.mock(DogRepository::class.java)

    private val citaOriginal = CitaFirestore(
        id = "cita123",
        turno = 4,
        nombre = "Toby",
        raza = "akita",
        propietario = "Ana",
        telefono = "3001234567",
        sintoma = "No come",
        imagenUrl = "https://images.dog.ceo/akita.jpg"
    )

    private lateinit var viewModel: EditarCitaViewModel

    @Before
    fun preparar() {
        // viewModelScope usa Dispatchers.Main; en la prueba lo reemplazamos por uno controlable.
        Dispatchers.setMain(dispatcher)
        viewModel = EditarCitaViewModel(citaRepository, dogRepository)
    }

    @After
    fun restaurar() {
        Dispatchers.resetMain()
    }

    /** Carga la cita y deja el ViewModel listo para editar. */
    private suspend fun cargarCitaOriginal() {
        Mockito.`when`(citaRepository.obtenerPorId("cita123")).thenReturn(citaOriginal)
        Mockito.`when`(dogRepository.listarRazas()).thenReturn(listOf("akita", "boxer"))
        viewModel.cargarDatosIniciales("cita123")
        dispatcher.scheduler.advanceUntilIdle()
    }

    // ---------- cargarDatosIniciales ----------

    @Test
    fun cargarConIdValidoPublicaLaCitaYLasRazas() = runTest(dispatcher) {
        cargarCitaOriginal()

        assertEquals(citaOriginal, viewModel.citaActual.value)
        assertEquals(listOf("akita", "boxer"), viewModel.listaRazas.value)
        assertFalse(viewModel.cargando.value!!)
        assertNull(viewModel.resultado.value)
    }

    @Test
    fun cargarCitaInexistentePublicaErrorDeCarga() = runTest(dispatcher) {
        Mockito.`when`(citaRepository.obtenerPorId("noExiste")).thenReturn(null)
        Mockito.`when`(dogRepository.listarRazas()).thenReturn(emptyList())

        viewModel.cargarDatosIniciales("noExiste")
        advanceUntilIdle()

        assertNull(viewModel.citaActual.value)
        assertEquals(Resultado.ERROR_CARGA, viewModel.resultado.value)
    }

    @Test
    fun cargarConIdVacioNoConsultaFirestore() = runTest(dispatcher) {
        viewModel.cargarDatosIniciales("")
        advanceUntilIdle()

        assertEquals(Resultado.ERROR_CARGA, viewModel.resultado.value)
        Mockito.verifyNoInteractions(citaRepository)
    }

    @Test
    fun cargarSinInternetParaRazasMantieneLaCita() = runTest(dispatcher) {
        Mockito.`when`(citaRepository.obtenerPorId("cita123")).thenReturn(citaOriginal)
        Mockito.`when`(dogRepository.listarRazas()).thenThrow(RuntimeException("Sin internet"))

        viewModel.cargarDatosIniciales("cita123")
        advanceUntilIdle()

        assertEquals(citaOriginal, viewModel.citaActual.value)
        assertEquals(emptyList<String>(), viewModel.listaRazas.value)
    }

    // ---------- guardarCambios ----------

    @Test
    fun guardarConLaMismaRazaNoPideImagenYConservaTurno() = runTest(dispatcher) {
        cargarCitaOriginal()

        viewModel.guardarCambios(" Max ", "Akita", "Luis", "3109876543")
        advanceUntilIdle()

        val esperada = citaOriginal.copy(
            nombre = "Max",
            propietario = "Luis",
            telefono = "3109876543"
        )
        Mockito.verify(citaRepository).actualizar(esperada)
        Mockito.verify(dogRepository, Mockito.never()).obtenerImagen(Mockito.anyString())
        assertEquals(Resultado.ACTUALIZADA, viewModel.resultado.value)
    }

    @Test
    fun guardarConOtraRazaPideImagenNuevaDeEsaRaza() = runTest(dispatcher) {
        cargarCitaOriginal()
        Mockito.`when`(dogRepository.obtenerImagen("boxer")).thenReturn("https://images.dog.ceo/boxer.jpg")

        viewModel.guardarCambios("Toby", "Boxer", "Ana", "3001234567")
        advanceUntilIdle()

        val esperada = citaOriginal.copy(
            raza = "boxer",
            imagenUrl = "https://images.dog.ceo/boxer.jpg"
        )
        // El turno (4), el id y el síntoma siguen iguales.
        Mockito.verify(citaRepository).actualizar(esperada)
        assertEquals(Resultado.ACTUALIZADA, viewModel.resultado.value)
    }

    @Test
    fun guardarCuandoFallaFirestorePublicaErrorDeGuardado() = runTest(dispatcher) {
        cargarCitaOriginal()
        Mockito.`when`(citaRepository.actualizar(citaOriginal))
            .thenThrow(RuntimeException("Firestore no disponible"))

        viewModel.guardarCambios("Toby", "akita", "Ana", "3001234567")
        advanceUntilIdle()

        assertEquals(Resultado.ERROR_GUARDADO, viewModel.resultado.value)
        assertFalse(viewModel.cargando.value!!)
    }

    @Test
    fun guardarSinCitaCargadaNoHaceNada() = runTest(dispatcher) {
        viewModel.guardarCambios("Toby", "akita", "Ana", "3001234567")
        advanceUntilIdle()

        Mockito.verifyNoInteractions(citaRepository)
        assertNull(viewModel.resultado.value)
    }

    // ---------- consumirResultado ----------

    @Test
    fun consumirResultadoLimpiaElEvento() = runTest(dispatcher) {
        cargarCitaOriginal()
        viewModel.guardarCambios("Toby", "akita", "Ana", "3001234567")
        advanceUntilIdle()

        viewModel.consumirResultado()

        assertNull(viewModel.resultado.value)
    }
}
