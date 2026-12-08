package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.repository.AuthRepository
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
import org.mockito.Mockito

/** Prueba los estados de Login y Registro sin conectarse a Firebase. */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    // Ejecuta las actualizaciones de LiveData en el hilo de la prueba.
    @get:Rule
    val liveData = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()
    // Mockito sustituye el repositorio real para simular respuestas de autenticación.
    private val repository = Mockito.mock(AuthRepository::class.java)
    private val email = "usuario@example.com"
    private val password = "123456"

    @Before
    fun preparar() {
        // viewModelScope usa Main; lo sustituimos por un dispatcher controlable.
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun restaurar() {
        // Evita que el dispatcher de esta prueba afecte a las demás.
        Dispatchers.resetMain()
    }

    @Test
    fun loginExitosoPublicaResultadoYSePuedeConsumir() = runTest(dispatcher) {
        val viewModel = LoginViewModel(repository)
        viewModel.iniciarSesion(" $email ", password)
        assertEquals(LoginViewModel.Estado.CARGANDO, viewModel.estado.value)

        // Ejecuta la corrutina pendiente antes de comprobar el resultado.
        advanceUntilIdle()

        Mockito.verify(repository).iniciarSesion(email, password)
        assertEquals(LoginViewModel.Estado.EXITO, viewModel.estado.value)
        // La pantalla consume el éxito después de recibirlo para no repetirlo.
        viewModel.consumirResultado()
        assertEquals(LoginViewModel.Estado.LISTO, viewModel.estado.value)
    }

    @Test
    fun loginFallidoPublicaSuError() = runTest(dispatcher) {
        // Simula un fallo del servicio sin usar una cuenta de Firebase.
        Mockito.`when`(repository.iniciarSesion(email, password)).thenThrow(IllegalStateException())
        val viewModel = LoginViewModel(repository)
        viewModel.iniciarSesion(email, password)

        advanceUntilIdle()

        assertEquals(LoginViewModel.Estado.ERROR_LOGIN, viewModel.estado.value)
    }

    @Test
    fun registroExitosoPublicaResultado() = runTest(dispatcher) {
        val viewModel = LoginViewModel(repository)
        viewModel.registrar(email, password)

        advanceUntilIdle()

        Mockito.verify(repository).registrar(email, password)
        assertEquals(LoginViewModel.Estado.EXITO, viewModel.estado.value)
    }

    @Test
    fun registroFallidoPublicaSuError() = runTest(dispatcher) {
        Mockito.`when`(repository.registrar(email, password)).thenThrow(IllegalStateException())
        val viewModel = LoginViewModel(repository)
        viewModel.registrar(email, password)

        advanceUntilIdle()

        assertEquals(LoginViewModel.Estado.ERROR_REGISTRO, viewModel.estado.value)
    }
}
