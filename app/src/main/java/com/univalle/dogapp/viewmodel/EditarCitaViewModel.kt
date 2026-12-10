package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.CitaFirestoreRepository
import com.univalle.dogapp.repository.DogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/**
 * HU 5.0 - Editar Cita.
 *
 * Lógica de la pantalla: carga la cita desde Firestore, ofrece las razas de
 * dog.ceo y guarda los cambios conservando el turno y el síntoma.
 * Hilt entrega los dos repositorios por el constructor (@Inject).
 */
@HiltViewModel
class EditarCitaViewModel @Inject constructor(
    private val citaRepository: CitaFirestoreRepository,
    private val dogRepository: DogRepository
) : ViewModel() {

    /** Resultados de un solo uso que la vista muestra y luego consume. */
    enum class Resultado { ACTUALIZADA, ERROR_CARGA, ERROR_GUARDADO }

    private val _citaActual = MutableLiveData<CitaFirestore?>(null)
    val citaActual: LiveData<CitaFirestore?> = _citaActual

    private val _listaRazas = MutableLiveData<List<String>>(emptyList())
    val listaRazas: LiveData<List<String>> = _listaRazas

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _resultado = MutableLiveData<Resultado?>(null)
    val resultado: LiveData<Resultado?> = _resultado

    /** Criterios 2 y 3: trae la cita a editar y la lista de razas. */
    fun cargarDatosIniciales(citaId: String) {
        // Si ya se cargó (por ejemplo, al girar el celular) no se vuelve a consultar.
        if (_citaActual.value != null) return

        if (citaId.isBlank()) {
            _resultado.value = Resultado.ERROR_CARGA
            return
        }

        viewModelScope.launch {
            _cargando.value = true

            // 1. La cita desde Firestore.
            try {
                val cita = citaRepository.obtenerPorId(citaId)
                if (cita == null) {
                    _resultado.value = Resultado.ERROR_CARGA
                } else {
                    _citaActual.value = cita
                }
            } catch (e: Exception) {
                _resultado.value = Resultado.ERROR_CARGA
            }

            // 2. Las razas desde dog.ceo. Si falla, el formulario sigue funcionando sin sugerencias.
            _listaRazas.value = try {
                dogRepository.listarRazas()
            } catch (e: Exception) {
                emptyList()
            }

            _cargando.value = false
        }
    }

    /** Criterio 8: actualiza la cita en Firestore y avisa a la vista. */
    fun guardarCambios(
        nombre: String,
        raza: String,
        propietario: String,
        telefono: String
    ) {
        val original = _citaActual.value ?: return
        // Evita guardar dos veces si se presiona el botón muy rápido.
        if (_cargando.value == true) return

        val razaNueva = raza.trim().lowercase()

        viewModelScope.launch {
            _cargando.value = true
            try {
                // Solo se pide una imagen nueva si la raza cambió.
                val imagen = if (razaNueva == original.raza.trim().lowercase()) {
                    original.imagenUrl
                } else {
                    try {
                        dogRepository.obtenerImagen(razaNueva)
                    } catch (e: Exception) {
                        original.imagenUrl
                    }
                }

                // copy() conserva id, turno y síntoma; solo cambia lo editado.
                val modificada = original.copy(
                    nombre = nombre.trim(),
                    raza = razaNueva,
                    propietario = propietario.trim(),
                    telefono = telefono.trim(),
                    imagenUrl = imagen
                )

                citaRepository.actualizar(modificada)
                _citaActual.value = modificada
                _resultado.value = Resultado.ACTUALIZADA
            } catch (e: Exception) {
                _resultado.value = Resultado.ERROR_GUARDADO
            } finally {
                _cargando.value = false
            }
        }
    }

    /** La vista lo llama después de mostrar un resultado, para no repetirlo al girar. */
    fun consumirResultado() {
        _resultado.value = null
    }
}
