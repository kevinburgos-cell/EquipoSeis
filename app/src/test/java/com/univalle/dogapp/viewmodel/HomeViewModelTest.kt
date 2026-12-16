package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.CitaFirestoreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    @Mock
    lateinit var repository: CitaFirestoreRepository

    private lateinit var mocks: AutoCloseable
    private lateinit var viewModel: HomeViewModel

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
        viewModel = HomeViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        mocks.close()
    }

    @Test
    fun `test método cargarCitas publica la lista del repositorio`() = runBlocking {
        //given
        val citas = listOf(cita, cita.copy(id = "cita-2", turno = 2, nombre = "Max"))
        `when`(repository.listarTodas()).thenReturn(flowOf(citas))

        //when
        viewModel.cargarCitas()

        //then
        verify(repository).listarTodas()
        assertEquals(citas, viewModel.citas.value)
        assertFalse(viewModel.errorCarga.value!!)
    }

    @Test
    fun `test método cargarCitas con lista vacía publica lista vacía sin error`() = runBlocking {
        //given
        `when`(repository.listarTodas()).thenReturn(flowOf(emptyList()))

        //when
        viewModel.cargarCitas()

        //then
        assertEquals(emptyList<CitaFirestore>(), viewModel.citas.value)
        assertFalse(viewModel.errorCarga.value!!)
    }

    @Test
    fun `test método cargarCitas con error del repositorio no lanza excepción`() = runBlocking {
        //given
        `when`(repository.listarTodas()).thenReturn(flow { throw IllegalStateException("Sin conexión") })

        //when
        viewModel.cargarCitas()

        //then
        assertEquals(emptyList<CitaFirestore>(), viewModel.citas.value)
        assertTrue(viewModel.errorCarga.value!!)
    }

    @Test
    fun `test método consumirError limpia el aviso de error`() = runBlocking {
        //given
        `when`(repository.listarTodas()).thenReturn(flow { throw IllegalStateException("Sin conexión") })
        viewModel.cargarCitas()
        assertTrue(viewModel.errorCarga.value!!)

        //when
        viewModel.consumirError()

        //then
        assertFalse(viewModel.errorCarga.value!!)
    }

    @Test
    fun `test método cargarCitas con cancelación no activa error de carga`() = runBlocking {
        //given
        `when`(repository.listarTodas()).thenReturn(flow { throw CancellationException("Cancelado") })

        //when
        viewModel.cargarCitas()

        //then
        assertEquals(emptyList<CitaFirestore>(), viewModel.citas.value)
        assertFalse(viewModel.errorCarga.value!!)
    }

    @Test
    fun `test método cargarCitas dos veces reemplaza la escucha anterior`() = runBlocking {
        //given
        val primeras = listOf(cita)
        val nuevas = listOf(cita.copy(id = "cita-2", turno = 2, nombre = "Max"))
        `when`(repository.listarTodas())
            .thenReturn(flowOf(primeras))
            .thenReturn(flowOf(nuevas))

        //when
        viewModel.cargarCitas()
        viewModel.cargarCitas()

        //then
        verify(repository, times(2)).listarTodas()
        assertEquals(nuevas, viewModel.citas.value)
        assertFalse(viewModel.errorCarga.value!!)
    }
}
