package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * HU 1.0 - Login y Registro (ViewModel).
 *
 * Recibe las acciones del Fragment y publica el estado que la vista observa.
 * Hilt inyecta AuthRepository; la vista nunca llama a Firebase directamente.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    // LISTO: esperando datos; CARGANDO: solicitud en curso; EXITO: navegar al Home;
    // ERROR_LOGIN / ERROR_REGISTRO: mostrar el mensaje correspondiente.
    enum class Estado { LISTO, CARGANDO, EXITO, ERROR_LOGIN, ERROR_REGISTRO }

    private val _estado = MutableLiveData(Estado.LISTO)
    val estado: LiveData<Estado> = _estado

    /** Valida correo y contraseña con Firebase; si falla publica ERROR_LOGIN. */
    fun iniciarSesion(email: String, password: String) =
        autenticar(Estado.ERROR_LOGIN) { repository.iniciarSesion(email.trim(), password) }

    /** Crea la cuenta con Firebase; si falla publica ERROR_REGISTRO. */
    fun registrar(email: String, password: String) =
        autenticar(Estado.ERROR_REGISTRO) { repository.registrar(email.trim(), password) }

    /** Limpia el aviso ya atendido para no repetirlo al recrear la vista. */
    fun consumirResultado() {
        _estado.value = Estado.LISTO
    }

    /**
     * Ejecuta la operación de autenticación en una corrutina y traduce el
     * resultado a un Estado. La CancellationException se relanza para que
     * viewModelScope pueda cancelar el trabajo sin tratarlo como error.
     */
    private fun autenticar(error: Estado, operacion: suspend () -> Unit) {
        // Ambos botones comparten el estado: solo se permite una solicitud a la vez.
        if (_estado.value == Estado.CARGANDO) return
        _estado.value = Estado.CARGANDO
        viewModelScope.launch {
            _estado.value = try {
                operacion()
                Estado.EXITO
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error
            }
        }
    }
}
