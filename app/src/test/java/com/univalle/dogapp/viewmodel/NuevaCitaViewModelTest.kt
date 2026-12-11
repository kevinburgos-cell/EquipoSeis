package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.DogRepository
import com.univalle.dogapp.repository.firestore.CitaRepository
import com.univalle.dogapp.viewmodel.NuevaCitaViewModel.EstadoGuardado
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

/**
 * Pruebas de NuevaCitaViewModel (HU 3.0).
 *
 * No se conecta a Firestore ni a dog.ceo: CitaRepository y DogRepository se
 * sustituyen por mocks de Mockito. El patrón de cada prueba es given/when/then.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NuevaCitaViewModelTest {

    // Hace que LiveData publique sus valores en el hilo de la prueba.
    @get:Rule
    val liveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    // Interfaces/clases falsas: deciden qué responden y verifican cómo se usan.
    private val repository: CitaRepository = mock()
    private val dogRepository: DogRepository = mock()

    private lateinit var viewModel: NuevaCitaViewModel

    @Before
    fun preparar() {
        // viewModelScope usa Dispatchers.Main; lo reemplazamos por uno controlable.
        Dispatchers.setMain(dispatcher)
        viewModel = NuevaCitaViewModel(repository, dogRepository)
    }

    @After
    fun restaurar() {
        Dispatchers.resetMain()
    }

    // ---------- actualizarFormulario: estado del botón ----------

    @Test
    fun dadoFormularioConUnCampoVacio_cuandoSeActualiza_entoncesBotonDeshabilitado() {
        // given: falta el nombre del propietario
        // when
        viewModel.actualizarFormulario(
            nombre = "Toby",
            raza = "akita",
            propietario = "",
            telefono = "3001234567"
        )

        // then
        assertEquals(false, viewModel.botonHabilitado.value)
    }

    @Test
    fun dadoFormularioConLosCuatroCamposLlenos_cuandoSeActualiza_entoncesBotonHabilitado() {
        // given / when
        viewModel.actualizarFormulario(
            nombre = "Toby",
            raza = "akita",
            propietario = "Ana",
            telefono = "3001234567"
        )

        // then
        assertEquals(true, viewModel.botonHabilitado.value)
    }

    // ---------- guardarCita ----------

    @Test
    fun dadosCamposValidos_cuandoGuarda_entoncesSuccessYGuardaUnaVezConLosDatosCorrectos() =
        runTest(dispatcher) {
            // given: la imagen de la raza y una cita esperada con los datos normalizados
            val imagen = "https://images.dog.ceo/akita.jpg"
            val citaEsperada = CitaFirestore(
                nombre = "Toby",
                raza = "akita",
                propietario = "Ana",
                telefono = "3001234567",
                sintoma = "No come",
                imagenUrl = imagen
            )
            whenever(dogRepository.obtenerImagen("akita")).thenReturn(imagen)
            whenever(repository.insertar(any())).thenReturn(
                citaEsperada.copy(id = "cita1", turno = 1)
            )

            // when
            viewModel.guardarCita(
                nombre = " Toby ",
                raza = " Akita ",
                propietario = " Ana ",
                telefono = " 3001234567 ",
                sintoma = "No come"
            )
            assertEquals(EstadoGuardado.Loading, viewModel.estado.value)
            advanceUntilIdle()

            // then: se guardó una sola vez con los datos correctos y terminó en Success
            verify(repository, times(1)).insertar(citaEsperada)
            assertEquals(EstadoGuardado.Success, viewModel.estado.value)
        }

    @Test
    fun dadosCamposValidos_cuandoElRepositorioFalla_entoncesPublicaErrorYSinSuccess() =
        runTest(dispatcher) {
            // given: la imagen se obtiene, pero Firestore falla al insertar
            whenever(dogRepository.obtenerImagen("akita")).thenReturn("https://imagen")
            whenever(repository.insertar(any())).thenThrow(RuntimeException("Firestore caído"))

            // when
            viewModel.guardarCita(
                nombre = "Toby",
                raza = "akita",
                propietario = "Ana",
                telefono = "3001234567",
                sintoma = "No come"
            )
            advanceUntilIdle()

            // then: estado Error (no Success) y solo se intentó guardar una vez
            assertEquals(
                EstadoGuardado.Error(NuevaCitaViewModel.MENSAJE_ERROR_GUARDADO),
                viewModel.estado.value
            )
            verify(repository, times(1)).insertar(any())
        }

    @Test
    fun dadosLosCuatroCampos_cuandoNoHaySintoma_entoncesErrorSeleccionaSintomaYNoGuarda() {
        // given: el spinner conserva su valor por defecto "Síntomas"
        // when
        viewModel.guardarCita(
            nombre = "Toby",
            raza = "akita",
            propietario = "Ana",
            telefono = "3001234567",
            sintoma = "Síntomas"
        )

        // then: no se consulta la imagen ni se guarda en Firestore
        assertEquals(
            EstadoGuardado.Error(NuevaCitaViewModel.MENSAJE_SIN_SINTOMA),
            viewModel.estado.value
        )
        verifyNoInteractions(repository)
        verifyNoInteractions(dogRepository)
    }

    @Test
    fun dadoUnCampoVacio_cuandoIntentaGuardar_entoncesErrorYNoLlamaAlRepositorio() {
        // given: el botón debería estar inactivo, pero el ViewModel también valida
        // when
        viewModel.guardarCita(
            nombre = "Toby",
            raza = "akita",
            propietario = "",
            telefono = "3001234567",
            sintoma = "No come"
        )

        // then
        assertEquals(
            EstadoGuardado.Error(NuevaCitaViewModel.MENSAJE_CAMPOS_INCOMPLETOS),
            viewModel.estado.value
        )
        verifyNoInteractions(repository)
    }

    // ---------- cargarRazas ----------

    @Test
    fun cuandoCargaRazas_entoncesPublicaLaListaDelRepositorio() = runTest(dispatcher) {
        // given
        whenever(dogRepository.listarRazas()).thenReturn(listOf("akita", "boxer"))

        // when
        viewModel.cargarRazas()
        advanceUntilIdle()

        // then
        assertEquals(listOf("akita", "boxer"), viewModel.razas.value)
    }

    @Test
    fun cuandoCargaRazasFalla_entoncesPublicaListaVacia() = runTest(dispatcher) {
        // given: no hay internet
        whenever(dogRepository.listarRazas()).thenThrow(RuntimeException("Sin internet"))

        // when
        viewModel.cargarRazas()
        advanceUntilIdle()

        // then: la pantalla sigue funcionando sin sugerencias
        assertEquals(emptyList<String>(), viewModel.razas.value)
    }

    // ---------- reiniciarEstado ----------

    @Test
    fun despuesDeGuardar_cuandoReiniciaEstado_entoncesVuelveAIdleYReactivaElBoton() =
        runTest(dispatcher) {
            // given: un formulario completo que se guardó correctamente
            whenever(dogRepository.obtenerImagen("akita")).thenReturn("https://imagen")
            whenever(repository.insertar(any())).thenReturn(CitaFirestore())
            viewModel.actualizarFormulario("Toby", "akita", "Ana", "3001234567")
            viewModel.guardarCita("Toby", "akita", "Ana", "3001234567", "No come")
            advanceUntilIdle()
            assertEquals(EstadoGuardado.Success, viewModel.estado.value)

            // when
            viewModel.reiniciarEstado()

            // then
            assertEquals(EstadoGuardado.Idle, viewModel.estado.value)
            assertEquals(true, viewModel.botonHabilitado.value)
        }
}
