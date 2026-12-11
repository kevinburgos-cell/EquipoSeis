package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.DogRepository
import com.univalle.dogapp.repository.firestore.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

/**
 * ViewModel de la HU 3.0 (Nueva Cita).
 *
 * Toda la lógica del formulario vive aquí: habilitar el botón, validar el
 * síntoma, pedir la imagen de la raza a dog.ceo y guardar la cita en Firestore.
 * El Fragment solo pinta la pantalla y escucha los eventos.
 */
@HiltViewModel
class NuevaCitaViewModel @Inject constructor(
    private val repository: CitaRepository,
    private val dogRepository: DogRepository
) : ViewModel() {

    /** Estados de UI del guardado. */
    sealed class EstadoGuardado {
        data object Idle : EstadoGuardado()
        data object Loading : EstadoGuardado()
        data object Success : EstadoGuardado()
        data class Error(val mensaje: String) : EstadoGuardado()
    }

    // Razas que alimentan el AutoCompleteTextView.
    private val _razas = MutableLiveData<List<String>>(emptyList())
    val razas: LiveData<List<String>> = _razas

    // Estado del guardado: Idle, Loading, Success o Error.
    private val _estado = MutableLiveData<EstadoGuardado>(EstadoGuardado.Idle)
    val estado: LiveData<EstadoGuardado> = _estado

    // El botón Guardar Cita solo se habilita con los cuatro campos llenos.
    private val _botonHabilitado = MutableLiveData(false)
    val botonHabilitado: LiveData<Boolean> = _botonHabilitado

    // Últimos valores del formulario, para recalcular el botón al salir de Loading.
    private var nombreActual = ""
    private var razaActual = ""
    private var propietarioActual = ""
    private var telefonoActual = ""

    /** Trae las razas de https://dog.ceo/api/breeds/list/all. */
    fun cargarRazas() {
        viewModelScope.launch {
            _razas.value = try {
                dogRepository.listarRazas()
            } catch (e: Exception) {
                // Sin internet la pantalla sigue funcionando, solo sin sugerencias.
                emptyList()
            }
        }
    }

    /** La vista informa los valores actuales para decidir si el botón se habilita. */
    fun actualizarFormulario(
        nombre: String,
        raza: String,
        propietario: String,
        telefono: String
    ) {
        nombreActual = nombre
        razaActual = raza
        propietarioActual = propietario
        telefonoActual = telefono
        _botonHabilitado.value = camposCompletos() && _estado.value !is EstadoGuardado.Loading
    }

    /**
     * Valida el síntoma, obtiene la imagen de la raza y guarda la cita.
     *
     * - Si falta un campo, no llama al repositorio.
     * - Si no hay síntoma, publica Error("Selecciona un síntoma").
     * - Mientras guarda publica Loading.
     * - Al terminar publica Success o Error(mensaje).
     */
    fun guardarCita(
        nombre: String,
        raza: String,
        propietario: String,
        telefono: String,
        sintoma: String
    ) {
        // Evita guardados duplicados por doble toque.
        if (_estado.value is EstadoGuardado.Loading) return

        val nombreLimpio = nombre.trim()
        val razaLimpia = raza.trim()
        val propietarioLimpio = propietario.trim()
        val telefonoLimpio = telefono.trim()
        val sintomaLimpio = sintoma.trim()

        if (nombreLimpio.isBlank() || razaLimpia.isBlank() ||
            propietarioLimpio.isBlank() || telefonoLimpio.isBlank()
        ) {
            _botonHabilitado.value = false
            _estado.value = EstadoGuardado.Error(MENSAJE_CAMPOS_INCOMPLETOS)
            return
        }

        if (sintomaLimpio.isBlank() || sintomaLimpio.equals(SINTOMA_POR_DEFECTO, ignoreCase = true)) {
            _botonHabilitado.value = false
            _estado.value = EstadoGuardado.Error(MENSAJE_SIN_SINTOMA)
            return
        }

        _botonHabilitado.value = false
        _estado.value = EstadoGuardado.Loading

        viewModelScope.launch {
            _estado.value = try {
                val razaParaApi = razaLimpia.lowercase()
                val imagenUrl = obtenerImagen(razaParaApi)

                repository.insertar(
                    CitaFirestore(
                        nombre = nombreLimpio,
                        raza = razaParaApi,
                        propietario = propietarioLimpio,
                        telefono = telefonoLimpio,
                        sintoma = sintomaLimpio,
                        imagenUrl = imagenUrl
                    )
                )
                EstadoGuardado.Success
            } catch (e: Exception) {
                EstadoGuardado.Error(MENSAJE_ERROR_GUARDADO)
            }
        }
    }

    /** La vista lo llama después de mostrar el resultado, para volver a Idle. */
    fun reiniciarEstado() {
        _estado.value = EstadoGuardado.Idle
        _botonHabilitado.value = camposCompletos()
    }

    /** Imagen de la raza; si falla, intenta una aleatoria y por último deja la URL vacía. */
    private suspend fun obtenerImagen(raza: String): String =
        try {
            dogRepository.obtenerImagen(raza)
        } catch (e: Exception) {
            try {
                dogRepository.imagenAleatoria()
            } catch (e: Exception) {
                ""
            }
        }

    private fun camposCompletos(): Boolean =
        nombreActual.isNotBlank() && razaActual.isNotBlank() &&
            propietarioActual.isNotBlank() && telefonoActual.isNotBlank()

    companion object {
        const val SINTOMA_POR_DEFECTO = "Síntomas"
        const val MENSAJE_SIN_SINTOMA = "Selecciona un síntoma"
        const val MENSAJE_ERROR_GUARDADO = "No se pudo guardar la cita"
        const val MENSAJE_CAMPOS_INCOMPLETOS = "Completa todos los campos"
    }
}
