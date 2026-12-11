package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.widget.AppCompatButton
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.univalle.dogapp.R
import com.univalle.dogapp.viewmodel.EditarCitaViewModel
import com.univalle.dogapp.viewmodel.EditarCitaViewModel.Resultado
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 5.0 - Editar Cita (Vista).
 *
 * Solo pinta datos y avisa al ViewModel; no consulta Firestore ni la API.
 */
@AndroidEntryPoint
class EditarCitaFragment : Fragment(R.layout.fragment_editar_cita) {

    private val viewModel: EditarCitaViewModel by viewModels()

    private lateinit var etNombre: TextInputEditText
    private lateinit var actvRaza: AutoCompleteTextView
    private lateinit var etPropietario: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var btnEditar: AppCompatButton
    private lateinit var progressBar: ProgressBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etNombre = view.findViewById(R.id.etNombreMascota)
        actvRaza = view.findViewById(R.id.actvRaza)
        etPropietario = view.findViewById(R.id.etPropietario)
        etTelefono = view.findViewById(R.id.etTelefono)
        btnEditar = view.findViewById(R.id.btnEditarCita)
        progressBar = view.findViewById(R.id.progressEditar)

        // ID del documento de Firestore que envía el Detalle.
        val citaId = arguments?.getString("citaId").orEmpty()

        // Criterio 1: la flecha rosada vuelve al Detalle de la misma cita.
        view.findViewById<ImageButton>(R.id.btnBackEditar).setOnClickListener {
            findNavController().navigateUp()
        }

        // Criterios 6 y 7: el botón se habilita solo con los cuatro campos llenos.
        etNombre.doAfterTextChanged { validarCampos() }
        actvRaza.doAfterTextChanged { validarCampos() }
        etPropietario.doAfterTextChanged { validarCampos() }
        etTelefono.doAfterTextChanged { validarCampos() }

        // Criterio 2: precarga el formulario. Si el usuario ya escribió algo
        // (por ejemplo, antes de girar el celular), no se le borra.
        viewModel.citaActual.observe(viewLifecycleOwner) { cita ->
            if (cita != null && formularioVacio()) {
                etNombre.setText(cita.nombre)
                actvRaza.setText(cita.raza, false)
                etPropietario.setText(cita.propietario)
                etTelefono.setText(cita.telefono)
            }
        }

        // Criterio 3: sugerencias de razas para el AutoCompleteTextView.
        viewModel.listaRazas.observe(viewLifecycleOwner) { razas ->
            actvRaza.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, razas)
            )
        }

        // Loading: muestra el progreso y bloquea el botón mientras trabaja.
        viewModel.cargando.observe(viewLifecycleOwner) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            validarCampos()
        }

        // Criterio 8 y errores: cada resultado se muestra una sola vez.
        viewModel.resultado.observe(viewLifecycleOwner) { resultado ->
            when (resultado) {
                Resultado.ACTUALIZADA -> {
                    mostrar(R.string.editar_cita_actualizada)
                    findNavController().navigate(R.id.action_editar_cita_to_home)
                }
                Resultado.ERROR_CARGA -> {
                    mostrar(R.string.editar_error_cargar)
                    findNavController().navigateUp()
                }
                Resultado.ERROR_GUARDADO -> mostrar(R.string.editar_error_guardar)
                null -> return@observe
            }
            viewModel.consumirResultado()
        }

        btnEditar.setOnClickListener {
            viewModel.guardarCambios(
                nombre = etNombre.text.toString(),
                raza = actvRaza.text.toString(),
                propietario = etPropietario.text.toString(),
                telefono = etTelefono.text.toString()
            )
        }

        viewModel.cargarDatosIniciales(citaId)
    }

    /** El color del texto (blanco si está habilitado) lo pone selector_texto_boton en el XML. */
    private fun validarCampos() {
        val camposLlenos = !etNombre.text.isNullOrBlank() &&
                !actvRaza.text.isNullOrBlank() &&
                !etPropietario.text.isNullOrBlank() &&
                !etTelefono.text.isNullOrBlank()

        btnEditar.isEnabled = camposLlenos && viewModel.cargando.value != true
    }

    private fun formularioVacio() =
        etNombre.text.isNullOrEmpty() && actvRaza.text.isNullOrEmpty() &&
                etPropietario.text.isNullOrEmpty() && etTelefono.text.isNullOrEmpty()

    private fun mostrar(@StringRes mensaje: Int) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }
}
