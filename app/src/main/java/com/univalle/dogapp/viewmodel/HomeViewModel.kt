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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * HU 2.0 - Criterio 6: expone la lista de citas que vive en Firestore.
 *
 * El Flow de snapshots se observa mientras el ViewModel existe, por lo que
 * cualquier alta, edición o eliminación se refleja en el Home sin recargar.
 * El turno numérico se conserva aparte del id del documento.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: CitaFirestoreRepository
) : ViewModel() {

    private val _citas = MutableLiveData<List<CitaFirestore>>(emptyList())
    val citas: LiveData<List<CitaFirestore>> = _citas

    private val _errorCarga = MutableLiveData(false)
    val errorCarga: LiveData<Boolean> = _errorCarga

    private var escuchaCitas: Job? = null

    /** Criterio 6: empieza a escuchar la colección de citas del usuario actual. */
    fun cargarCitas() {
        // Si la vista se vuelve a crear, se reemplaza la escucha anterior.
        escuchaCitas?.cancel()
        escuchaCitas = viewModelScope.launch {
            try {
                repository.listarTodas().collect { lista ->
                    _citas.value = lista
                    _errorCarga.value = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _citas.value = emptyList()
                _errorCarga.value = true
            }
        }
    }

    /** Limpia el aviso para que no se repita al girar la pantalla. */
    fun consumirError() {
        _errorCarga.value = false
    }
}
