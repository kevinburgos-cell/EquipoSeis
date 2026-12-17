package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentEditarCitaBinding
import com.univalle.dogapp.viewmodel.EditarCitaViewModel
import com.univalle.dogapp.viewmodel.EditarCitaViewModel.Resultado
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 5.0 - Editar Cita (Vista).
 *
 * Solo pinta datos y avisa al ViewModel; no consulta Firestore ni la API.
 * Usa ViewBinding (FragmentEditarCitaBinding) para acceder a los controles
 * definidos en fragment_editar_cita.xml sin findViewById.
 */
@AndroidEntryPoint
class EditarCitaFragment : Fragment() {

    // ViewBinding: se infla en onCreateView y se libera en onDestroyView.
    private var _binding: FragmentEditarCitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditarCitaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Infla fragment_editar_cita.xml y expone las vistas como propiedades de binding.
        _binding = FragmentEditarCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ID del documento de Firestore que envía el Detalle.
        val citaId = arguments?.getString("citaId").orEmpty()

        // Criterio 1: la flecha rosada vuelve al Detalle de la misma cita.
        binding.btnBackEditar.setOnClickListener {
            findNavController().navigateUp()
        }

        // Criterios 6 y 7: el botón se habilita solo con los cuatro campos llenos.
        binding.etNombreMascota.doAfterTextChanged { validarCampos() }
        binding.actvRaza.doAfterTextChanged { validarCampos() }
        binding.etPropietario.doAfterTextChanged { validarCampos() }
        binding.etTelefono.doAfterTextChanged { validarCampos() }

        // Criterio 2: precarga el formulario. Si el usuario ya escribió algo
        // (por ejemplo, antes de girar el celular), no se le borra.
        viewModel.citaActual.observe(viewLifecycleOwner) { cita ->
            if (cita != null && formularioVacio()) {
                binding.etNombreMascota.setText(cita.nombre)
                binding.actvRaza.setText(cita.raza, false)
                binding.etPropietario.setText(cita.propietario)
                binding.etTelefono.setText(cita.telefono)
            }
        }

        // Criterio 3: sugerencias de razas para el AutoCompleteTextView.
        viewModel.listaRazas.observe(viewLifecycleOwner) { razas ->
            binding.actvRaza.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, razas)
            )
        }

        // Loading: muestra el progreso y bloquea el botón mientras trabaja.
        viewModel.cargando.observe(viewLifecycleOwner) { cargando ->
            binding.progressEditar.visibility = if (cargando) View.VISIBLE else View.GONE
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

        // Criterio 8: envía al ViewModel lo escrito para actualizar la cita en Firestore.
        binding.btnEditarCita.setOnClickListener {
            viewModel.guardarCambios(
                nombre = binding.etNombreMascota.text.toString(),
                raza = binding.actvRaza.text.toString(),
                propietario = binding.etPropietario.text.toString(),
                telefono = binding.etTelefono.text.toString()
            )
        }

        // Criterios 2 y 3: pide al ViewModel cargar la cita y las razas de dog.ceo.
        viewModel.cargarDatosIniciales(citaId)
    }

    /** Criterios 6 y 7: habilita el botón solo si hay cuatro campos y no está cargando. */
    private fun validarCampos() {
        val camposLlenos = !binding.etNombreMascota.text.isNullOrBlank() &&
                !binding.actvRaza.text.isNullOrBlank() &&
                !binding.etPropietario.text.isNullOrBlank() &&
                !binding.etTelefono.text.isNullOrBlank()

        // La apariencia (color del texto) la controla selector_texto_boton en el XML.
        binding.btnEditarCita.isEnabled = camposLlenos && viewModel.cargando.value != true
    }

    /** Evita sobrescribir lo que el usuario ya escribió si LiveData vuelve a emitir. */
    private fun formularioVacio() =
        binding.etNombreMascota.text.isNullOrEmpty() && binding.actvRaza.text.isNullOrEmpty() &&
                binding.etPropietario.text.isNullOrEmpty() && binding.etTelefono.text.isNullOrEmpty()

    /** Muestra un aviso corto (Toast) con el texto indicado en strings.xml. */
    private fun mostrar(@StringRes mensaje: Int) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Se libera el binding para no retener la vista cuando el Fragment se destruye.
        _binding = null
    }
}
