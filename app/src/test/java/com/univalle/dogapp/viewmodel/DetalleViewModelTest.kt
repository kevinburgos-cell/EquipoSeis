package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.CitaFirestoreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    @Mock
    lateinit var repository: CitaFirestoreRepository

    private lateinit var mocks: AutoCloseable
    private lateinit var viewModel: DetalleViewModel

    private val cita = CitaFirestore(
        id = "cita-1",
        turno = 1,
        nombre = "Toby",
        raza = "akita",
        propietario = "Ana",
        telefono = "3001234567",
        sintoma = "No come",
        imagenUrl = "https://images.dog.ceo/breeds/akita/toby.jpg"
    )

    @Before
    fun setUp() {
        mocks = MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = DetalleViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        mocks.close()
    }

    private suspend fun cargarCitaEnElViewModel() {
        `when`(repository.obtenerPorId(cita.id)).thenReturn(cita)
        viewModel.cargarCita(cita.id)
    }

    @Test
    fun `test método cargarCita exitoso publica la cita`() = runBlocking {
        //given
        `when`(repository.obtenerPorId(cita.id)).thenReturn(cita)

        //when
        viewModel.cargarCita(cita.id)

        //then
        verify(repository).obtenerPorId(cita.id)
        assertEquals(cita, viewModel.cita.value)
        assertFalse(viewModel.citaNoEncontrada.value!!)
    }

    @Test
    fun `test método cargarCita no encontrada activa citaNoEncontrada`() = runBlocking {
        //given
        `when`(repository.obtenerPorId("no-existe")).thenReturn(null)

        //when
        viewModel.cargarCita("no-existe")

        //then
        verify(repository).obtenerPorId("no-existe")
        assertNull(viewModel.cita.value)
        assertTrue(viewModel.citaNoEncontrada.value!!)
    }

    @Test
    fun `test método cargarCita con error del repositorio activa citaNoEncontrada`() = runBlocking {
        //given
        `when`(repository.obtenerPorId(cita.id)).thenThrow(IllegalStateException("Sin conexión"))

        //when
        viewModel.cargarCita(cita.id)

        //then
        verify(repository).obtenerPorId(cita.id)
        assertNull(viewModel.cita.value)
        assertTrue(viewModel.citaNoEncontrada.value!!)
    }

    @Test
    fun `test método cargarCita con cancelación no activa citaNoEncontrada`() = runBlocking {
        //given
        `when`(repository.obtenerPorId(cita.id)).thenThrow(CancellationException("Cancelado"))

        //when
        viewModel.cargarCita(cita.id)

        //then
        assertNull(viewModel.cita.value)
        assertFalse(viewModel.citaNoEncontrada.value!!)
    }

    @Test
    fun `test método cargarCita con id vacío no consulta el repositorio`() = runBlocking {
        //given
        //when
        viewModel.cargarCita("")

        //then
        verifyNoInteractions(repository)
        assertTrue(viewModel.citaNoEncontrada.value!!)
    }

    @Test
    fun `test método eliminarCita exitoso llama una vez al repositorio`() = runBlocking {
        //given
        cargarCitaEnElViewModel()
        `when`(repository.eliminar(cita.id)).thenReturn(Unit)

        //when
        viewModel.eliminarCita()

        //then
        verify(repository, times(1)).eliminar(cita.id)
        assertEquals(true, viewModel.citaEliminada.value)
    }

    @Test
    fun `test método eliminarCita con error no notifica éxito`() = runBlocking {
        //given
        cargarCitaEnElViewModel()
        `when`(repository.eliminar(cita.id)).thenThrow(IllegalStateException("Sin permiso"))

        //when
        viewModel.eliminarCita()

        //then
        verify(repository, times(1)).eliminar(cita.id)
        assertEquals(false, viewModel.citaEliminada.value)
    }

    @Test
    fun `test método eliminarCita con cancelación no notifica resultado`() = runBlocking {
        //given
        cargarCitaEnElViewModel()
        `when`(repository.eliminar(cita.id)).thenThrow(CancellationException("Cancelado"))

        //when
        viewModel.eliminarCita()

        //then
        verify(repository, times(1)).eliminar(cita.id)
        assertNull(viewModel.citaEliminada.value)
    }

    @Test
    fun `test método eliminarCita sin cita cargada no consulta el repositorio`() = runBlocking {
        //given
        //when
        viewModel.eliminarCita()

        //then
        verifyNoInteractions(repository)
        assertNull(viewModel.citaEliminada.value)
    }

    @Test
    fun `test método consumirEliminada limpia el estado`() = runBlocking {
        //given
        cargarCitaEnElViewModel()
        `when`(repository.eliminar(cita.id)).thenReturn(Unit)
        viewModel.eliminarCita()
        assertEquals(true, viewModel.citaEliminada.value)

        //when
        viewModel.consumirEliminada()

        //then
        assertNull(viewModel.citaEliminada.value)
    }
}
