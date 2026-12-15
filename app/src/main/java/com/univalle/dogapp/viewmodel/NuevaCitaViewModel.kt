package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.model.GuardarCitaResponse
import com.univalle.dogapp.repository.firestore.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@HiltViewModel
class NuevaCitaViewModel @Inject constructor(private val citaRepository: CitaRepository) : ViewModel() {
    private val _progresState = MutableLiveData(false)
    val progresState: LiveData<Boolean> = _progresState

    private val _listBreeds = MutableLiveData<List<String>>()
    val listBreeds: LiveData<List<String>> = _listBreeds

    private val _saveResponse = MutableLiveData<GuardarCitaResponse?>()
    val saveResponse: LiveData<GuardarCitaResponse?> = _saveResponse

    fun validateFields(nombre: String, raza: String, propietario: String, telefono: String): Boolean =
        nombre.isNotBlank() && raza.isNotBlank() && propietario.isNotBlank() && telefono.isNotBlank()

    fun validateSintoma(sintoma: String): Boolean = sintoma.isNotBlank() && sintoma != "Síntomas"

    fun getBreeds() {
        if (_progresState.value == true || _listBreeds.value != null) return
        viewModelScope.launch {
            _progresState.value = true
            try {
                _listBreeds.value = citaRepository.getBreeds()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _listBreeds.value = emptyList()
            } finally {
                _progresState.value = false
            }
        }
    }

    fun saveCita(cita: CitaFirestore) {
        if (_progresState.value == true) return
        viewModelScope.launch {
            _progresState.value = true
            try {
                _saveResponse.value = when {
                    !validateFields(cita.nombre, cita.raza, cita.propietario, cita.telefono) ->
                        GuardarCitaResponse(false, "Completa todos los campos")
                    !validateSintoma(cita.sintoma) -> GuardarCitaResponse(false, "Selecciona un síntoma")
                    else -> citaRepository.saveCita(cita)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _saveResponse.value = GuardarCitaResponse(false, e.localizedMessage ?: "No se pudo guardar la cita")
            } finally {
                _progresState.value = false
            }
        }
    }

    fun consumirRespuesta() {
        _saveResponse.value = null
    }
}
