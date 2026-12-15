package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentNuevaCitaBinding
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.viewmodel.NuevaCitaViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NuevaCitaFragment : Fragment() {
    private var _binding: FragmentNuevaCitaBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NuevaCitaViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNuevaCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observerViewModel()
    }

    private fun controladores() {
        binding.btnAtras.setOnClickListener { findNavController().navigateUp() }
        binding.spSintomas.adapter = ArrayAdapter.createFromResource(
            requireContext(), R.array.sintomas, android.R.layout.simple_spinner_item
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        validarDatos()
        binding.btnGuardarCita.setOnClickListener {
            viewModel.saveCita(citaFormulario())
        }
    }

    private fun citaFormulario() = CitaFirestore(
        nombre = binding.etNombreMascota.text.toString(),
        raza = binding.actRaza.text.toString(),
        propietario = binding.etPropietario.text.toString(),
        telefono = binding.etTelefono.text.toString(),
        sintoma = binding.spSintomas.selectedItem.toString()
    )

    private fun validarDatos() {
        val listEditText = listOf(binding.etNombreMascota, binding.actRaza, binding.etPropietario, binding.etTelefono)
        listEditText.forEach { editText ->
            editText.addTextChangedListener { actualizarBoton(listEditText.all { !it.text.isNullOrEmpty() }) }
        }
    }

    private fun actualizarBoton(camposLlenos: Boolean = true) {
        val cita = citaFormulario()
        binding.btnGuardarCita.isEnabled = camposLlenos && viewModel.progresState.value != true &&
            viewModel.validateFields(cita.nombre, cita.raza, cita.propietario, cita.telefono)
    }

    private fun observerViewModel() {
        observerListBreeds()
        observerSaveResponse()
        observerProgress()
    }

    private fun observerListBreeds() {
        viewModel.listBreeds.observe(viewLifecycleOwner) { razas ->
            binding.actRaza.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, razas))
        }
        viewModel.getBreeds()
    }

    private fun observerSaveResponse() {
        viewModel.saveResponse.observe(viewLifecycleOwner) { respuesta ->
            if (respuesta == null) return@observe
            viewModel.consumirRespuesta()
            Toast.makeText(requireContext(), respuesta.message, Toast.LENGTH_SHORT).show()
            if (respuesta.isSuccess) findNavController().navigateUp()
        }
    }

    private fun observerProgress() {
        viewModel.progresState.observe(viewLifecycleOwner) { cargando ->
            binding.progressGuardar.isVisible = cargando
            actualizarBoton()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
