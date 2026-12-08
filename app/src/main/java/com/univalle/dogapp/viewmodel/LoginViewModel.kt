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

/** Recibe las acciones del Fragment y publica el estado que la vista observa. */
@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    enum class Estado { LISTO, CARGANDO, EXITO, ERROR_LOGIN, ERROR_REGISTRO }

    private val _estado = MutableLiveData(Estado.LISTO)
    val estado: LiveData<Estado> = _estado

    fun iniciarSesion(email: String, password: String) =
        autenticar(Estado.ERROR_LOGIN) { repository.iniciarSesion(email.trim(), password) }

    fun registrar(email: String, password: String) =
        autenticar(Estado.ERROR_REGISTRO) { repository.registrar(email.trim(), password) }

    fun consumirResultado() {
        // Limpia el aviso ya atendido para no repetirlo al recrear la vista.
        _estado.value = Estado.LISTO
    }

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
