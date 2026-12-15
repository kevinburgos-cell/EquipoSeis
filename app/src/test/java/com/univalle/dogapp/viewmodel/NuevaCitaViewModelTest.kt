package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.model.GuardarCitaResponse
import com.univalle.dogapp.repository.firestore.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class NuevaCitaViewModelTest {
    @get:Rule val rule = InstantTaskExecutorRule()
    @Mock lateinit var citaRepository: CitaRepository
    private lateinit var mocks: AutoCloseable
    private lateinit var viewModel: NuevaCitaViewModel
    private val cita = CitaFirestore(nombre = "Toby", raza = "akita", propietario = "Ana",
        telefono = "3001234567", sintoma = "No come")

    @Before
    fun setUp() {
        mocks = MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = NuevaCitaViewModel(citaRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        mocks.close()
    }

    @Test
    fun `test método saveCita guardado exitoso`() = runBlocking {
        //given
        val respuesta = GuardarCitaResponse(true, "Cita guardada")
        `when`(citaRepository.saveCita(cita)).thenAnswer {
            assertEquals(true, viewModel.progresState.value)
            respuesta
        }
        //when
        viewModel.saveCita(cita)
        //then
        verify(citaRepository).saveCita(cita)
        assertEquals(respuesta, viewModel.saveResponse.value)
        assertEquals(false, viewModel.progresState.value)
        viewModel.consumirRespuesta()
        assertNull(viewModel.saveResponse.value)
    }

    @Test
    fun `test método saveCita conserva el error del repositorio`() = runBlocking {
        //given
        val error = GuardarCitaResponse(false, "Sin permiso")
        `when`(citaRepository.saveCita(cita)).thenReturn(error)
        //when
        viewModel.saveCita(cita)
        //then
        verify(citaRepository).saveCita(cita)
        assertEquals(error, viewModel.saveResponse.value)
        assertEquals(false, viewModel.progresState.value)
    }

    @Test
    fun `test método saveCita excepción no produce éxito`() = runBlocking {
        //given
        `when`(citaRepository.saveCita(cita)).thenThrow(IllegalStateException("Sin conexión"))
        //when
        viewModel.saveCita(cita)
        //then
        assertEquals(GuardarCitaResponse(false, "Sin conexión"), viewModel.saveResponse.value)
        assertEquals(false, viewModel.progresState.value)
    }

    @Test
    fun `test método getBreeds publica las razas`() = runBlocking {
        //given
        val razas = listOf("akita", "boxer")
        `when`(citaRepository.getBreeds()).thenReturn(razas)
        //when
        viewModel.getBreeds()
        //then
        verify(citaRepository).getBreeds()
        assertEquals(razas, viewModel.listBreeds.value)
        assertEquals(false, viewModel.progresState.value)
    }

    @Test
    fun `test método validateFields requiere los cuatro campos`() {
        //given
        val campos = listOf(cita.nombre, cita.raza, cita.propietario, cita.telefono)
        //when
        fun validar(datos: List<String>) = viewModel.validateFields(datos[0], datos[1], datos[2], datos[3])
        //then
        assertTrue(validar(campos))
        campos.indices.forEach { index -> assertFalse(validar(campos.toMutableList().apply { set(index, "") })) }
    }

    @Test
    fun `test método validateSintoma y guardado sin síntoma`() {
        //given
        val sinSintoma = cita.copy(sintoma = "Síntomas")
        //when
        viewModel.saveCita(sinSintoma)
        //then
        assertTrue(viewModel.validateSintoma(cita.sintoma))
        assertFalse(viewModel.validateSintoma(sinSintoma.sintoma))
        assertFalse(viewModel.validateSintoma(""))
        assertEquals(GuardarCitaResponse(false, "Selecciona un síntoma"), viewModel.saveResponse.value)
        verifyNoInteractions(citaRepository)
    }
}
