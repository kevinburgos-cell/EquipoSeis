package com.univalle.dogapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.univalle.dogapp.model.Cita
import com.univalle.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * HU 2.0 - Criterio 6: expone la lista de citas que vive en Room.
 * El Flow del DAO se convierte en LiveData y se actualiza solo cuando
 * se inserta, edita o elimina una cita.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: CitaRepository
) : ViewModel() {


    val citas: LiveData<List<Cita>> = repository.listarTodas().asLiveData()
}
