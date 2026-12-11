package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentNuevaCitaBinding
import com.univalle.dogapp.viewmodel.NuevaCitaViewModel
import com.univalle.dogapp.viewmodel.NuevaCitaViewModel.EstadoGuardado
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 3.0 - Ventana Nueva Cita (DGPP6-5).
 *
 * La vista solo se encarga de mostrar datos y capturar eventos. La validación,
 * el estado del botón, la validación del síntoma y el guardado viven en
 * NuevaCitaViewModel.
 */
@AndroidEntryPoint
class NuevaCitaFragment : Fragment() {

    private var _binding: FragmentNuevaCitaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NuevaCitaViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNuevaCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarToolbar()
        configurarSintomas()
        configurarRazas()
        configurarFormulario()
        observarViewModel()
        actualizarFormulario()
    }

    /** Criterio 1: la flecha rosada vuelve al Home (HU 2.0). */
    private fun configurarToolbar() {
        binding.btnAtras.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /** Criterio 6: lista de síntomas definida en res/values/strings.xml. */
    private fun configurarSintomas() {
        val adapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.sintomas,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spSintomas.adapter = adapter
    }

    /** Criterio 3: razas traídas de dog.ceo y sugeridas en el AutoCompleteTextView. */
    private fun configurarRazas() {
        viewModel.razas.observe(viewLifecycleOwner) { razas ->
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                razas
            )
            binding.actRaza.setAdapter(adapter)
        }
        viewModel.cargarRazas()
    }

    /** Criterios 7 y 9: el ViewModel decide si el botón se habilita. */
    private fun configurarFormulario() {
        val campos: List<EditText> = listOf(
            binding.etNombreMascota,
            binding.actRaza,
            binding.etPropietario,
            binding.etTelefono
        )
        campos.forEach { campo ->
            campo.doAfterTextChanged { actualizarFormulario() }
        }

        binding.btnGuardarCita.setOnClickListener {
            viewModel.guardarCita(
                nombre = binding.etNombreMascota.text?.toString().orEmpty(),
                raza = binding.actRaza.text?.toString().orEmpty(),
                propietario = binding.etPropietario.text?.toString().orEmpty(),
                telefono = binding.etTelefono.text?.toString().orEmpty(),
                sintoma = binding.spSintomas.selectedItem?.toString().orEmpty()
            )
        }
    }

    /** Envía los valores actuales al ViewModel para que calcule el estado del botón. */
    private fun actualizarFormulario() {
        viewModel.actualizarFormulario(
            nombre = binding.etNombreMascota.text?.toString().orEmpty(),
            raza = binding.actRaza.text?.toString().orEmpty(),
            propietario = binding.etPropietario.text?.toString().orEmpty(),
            telefono = binding.etTelefono.text?.toString().orEmpty()
        )
    }

    /** Criterio 9: refleja Loading/Success/Error y navega solo cuando se guardó. */
    private fun observarViewModel() {
        viewModel.botonHabilitado.observe(viewLifecycleOwner) { habilitado ->
            binding.btnGuardarCita.isEnabled = habilitado
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            when (estado) {
                EstadoGuardado.Idle -> {
                    binding.progressGuardar.isVisible = false
                    actualizarFormulario()
                }

                EstadoGuardado.Loading -> {
                    binding.progressGuardar.isVisible = true
                    binding.btnGuardarCita.isEnabled = false
                }

                EstadoGuardado.Success -> {
                    binding.progressGuardar.isVisible = false
                    Toast.makeText(requireContext(), R.string.cita_guardada, Toast.LENGTH_SHORT).show()
                    viewModel.reiniciarEstado()
                    findNavController().navigate(R.id.action_nueva_cita_to_home)
                }

                is EstadoGuardado.Error -> {
                    binding.progressGuardar.isVisible = false
                    Toast.makeText(requireContext(), estado.mensaje, Toast.LENGTH_SHORT).show()
                    viewModel.reiniciarEstado()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
