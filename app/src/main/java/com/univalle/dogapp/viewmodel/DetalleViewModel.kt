package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.CitaFirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * HU 4.0 - Detalle de la cita.
 *
 * Criterio 6: consulta en Firestore la cita seleccionada por el id del documento.
 * Criterios 2 y 3: expone la cita para pintar las tarjetas.
 * Criterio 4: elimina el documento en Firestore.
 */
@HiltViewModel
class DetalleViewModel @Inject constructor(
    private val repository: CitaFirestoreRepository
) : ViewModel() {

    private val _cita = MutableLiveData<CitaFirestore?>()
    val cita: LiveData<CitaFirestore?> = _cita

    // Eventos de un solo uso para no repetir navegación o mensajes al rotar.
    private val _citaNoEncontrada = MutableLiveData(false)
    val citaNoEncontrada: LiveData<Boolean> = _citaNoEncontrada

    private val _citaEliminada = MutableLiveData<Boolean?>(null)
    val citaEliminada: LiveData<Boolean?> = _citaEliminada

    /** Criterio 6: busca el documento de Firestore que corresponde a la tarjeta tocada. */
    fun cargarCita(citaId: String) {
        if (citaId.isBlank()) {
            _citaNoEncontrada.value = true
            return
        }
        viewModelScope.launch {
            try {
                val cita = repository.obtenerPorId(citaId)
                if (cita == null) {
                    _citaNoEncontrada.value = true
                } else {
                    _cita.value = cita
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _citaNoEncontrada.value = true
            }
        }
    }

    /** Criterio 4: elimina el documento sin diálogo; la vista vuelve al Home. */
    fun eliminarCita() {
        val cita = _cita.value ?: return
        viewModelScope.launch {
            _citaEliminada.value = try {
                repository.eliminar(cita.id)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
        }
    }

    /** Limpia el evento para que el Fragment no vuelva a navegar o avisar al girar. */
    fun consumirEliminada() {
        _citaEliminada.value = null
    }
}
