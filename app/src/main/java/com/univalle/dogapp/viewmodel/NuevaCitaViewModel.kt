package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.repository.CitaFirestoreRepository
import com.univalle.dogapp.repository.DogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * ViewModel de la HU 3.0 (Nueva Cita).
 *
 * En MVVM el Fragment es la Vista: solo pinta y escucha. Este ViewModel pide
 * las razas a dog.ceo, obtiene la foto de la raza y guarda la cita en Firestore.
 * El repositorio asigna el turno numérico y el id del documento.
 */
@HiltViewModel
class NuevaCitaViewModel @Inject constructor(
    private val citaRepository: CitaFirestoreRepository,
    private val dogRepository: DogRepository
) : ViewModel() {

    // LiveData de solo lectura: lista de razas que llega desde dog.ceo.
    private val _razas = MutableLiveData<List<String>>(emptyList())
    val razas: LiveData<List<String>> = _razas

    // LiveData que avisa al Fragment si la cita se guardó (true) o falló (false).
    private val _guardado = MutableLiveData<Boolean?>(null)
    val guardado: LiveData<Boolean?> = _guardado

    /** Criterio 3: consume https://dog.ceo/api/breeds/list/all con Retrofit. */
    fun cargarRazas() {
        viewModelScope.launch {
            _razas.value = try {
                dogRepository.listarRazas()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Si no hay internet, el AutoCompleteTextView queda vacío pero la pantalla sigue funcionando.
                emptyList()
            }
        }
    }

    /** Criterio 10: obtiene la imagen de la raza y guarda la cita en Firestore. */
    fun guardarCita(
        nombre: String,
        raza: String,
        propietario: String,
        telefono: String,
        sintoma: String
    ) {
        val razaNormalizada = raza.trim().lowercase(Locale.ROOT)
        viewModelScope.launch {
            _guardado.value = try {
                val imagen = try {
                    // Imagen alusiva a la raza elegida.
                    dogRepository.obtenerImagen(razaNormalizada)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Si la raza no existe en la API, se usa una imagen aleatoria.
                    dogRepository.imagenAleatoria()
                }

                citaRepository.insertar(
                    CitaFirestore(
                        nombre = nombre.trim(),
                        raza = razaNormalizada,
                        propietario = propietario.trim(),
                        telefono = telefono.trim(),
                        sintoma = sintoma,
                        imagenUrl = imagen
                    )
                )
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
        }
    }

    /** Limpia el aviso para que no se repita al girar la pantalla. */
    fun reiniciarGuardado() {
        _guardado.value = null
    }
}
