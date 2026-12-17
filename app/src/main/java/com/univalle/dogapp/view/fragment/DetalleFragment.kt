package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentDetalleBinding
import com.univalle.dogapp.model.CitaFirestore
import com.univalle.dogapp.viewmodel.DetalleViewModel
import java.util.Locale
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 4.0 - Ventana Detalle de la Cita.
 *
 * Criterio 1: toolbar con el nombre de la mascota y flecha rosada al Home.
 * Criterio 2 y 3: tarjeta de imagen y tarjeta de información de la cita.
 * Criterio 4: FAB rosado elimina de Firestore y vuelve a la HU 2.0.
 * Criterio 5: FAB azul oscuro navega a la HU 5.0 enviando el id del documento.
 * Criterio 6: la cita se consulta en Firestore por su id.
 */
@AndroidEntryPoint
class DetalleFragment : Fragment() {

    private var _binding: FragmentDetalleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetalleViewModel by viewModels()

    private var citaActual: CitaFirestore? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarToolbar()
        configurarObservadores()
        configurarBotones()
        aplicarInsets()

        // Criterio 6: el Home envía el id del documento de Firestore.
        val citaId = arguments?.getString("citaId").orEmpty()
        viewModel.cargarCita(citaId)
    }

    /** Criterio 1: la flecha vuelve a la HU 2.0 (Home). */
    private fun configurarToolbar() {
        binding.btnAtrasDetalle.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /** Observa la cita cargada, el aviso de no encontrada y el resultado de eliminar. */
    private fun configurarObservadores() {
        viewModel.cita.observe(viewLifecycleOwner) { cita ->
            if (cita != null) {
                mostrarCita(cita)
            }
        }

        viewModel.citaNoEncontrada.observe(viewLifecycleOwner) { noEncontrada ->
            if (noEncontrada) {
                Toast.makeText(requireContext(), R.string.detalle_no_encontrada, Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.citaEliminada.observe(viewLifecycleOwner) { eliminada ->
            when (eliminada) {
                true -> {
                    viewModel.consumirEliminada()
                    findNavController().navigate(R.id.action_detalle_to_home)
                }

                false -> {
                    viewModel.consumirEliminada()
                    Toast.makeText(requireContext(), R.string.detalle_error_eliminar, Toast.LENGTH_SHORT).show()
                }

                null -> Unit
            }
        }
    }

    /** Criterios 2, 3 y 5. */
    private fun mostrarCita(cita: CitaFirestore) {
        citaActual = cita

        binding.tvTituloDetalle.text = cita.nombre
        // Criterio 3: se muestra el turno numérico, no el id del documento.
        binding.tvTurnoDetalle.text = getString(R.string.home_turno, cita.turno)
        binding.tvRazaDetalle.text = formatearRaza(cita.raza)
        binding.tvSintomaDetalle.text = cita.sintoma
        binding.tvPropietarioDetalle.text = getString(R.string.detalle_propietario, cita.propietario)
        binding.tvTelefonoDetalle.text = getString(R.string.detalle_telefono, cita.telefono)
        binding.ivMascotaDetalle.contentDescription =
            getString(R.string.home_foto_mascota, cita.nombre)

        Glide.with(binding.ivMascotaDetalle)
            .load(cita.imagenUrl)
            .placeholder(R.drawable.dog_head)
            .error(R.drawable.dog_head)
            .centerCrop()
            .into(binding.ivMascotaDetalle)
    }

    /** Criterios 4 y 5: el FAB rosado elimina la cita y el FAB azul abre Editar Cita. */
    private fun configurarBotones() {
        // Criterio 4: eliminar de Firestore sin confirmación y volver al Home.
        binding.fabEliminar.setOnClickListener {
            viewModel.eliminarCita()
        }

        // Criterio 5: abrir la HU 5.0 con el id del documento actual.
        binding.fabEditar.setOnClickListener {
            val cita = citaActual ?: return@setOnClickListener
            findNavController().navigate(
                R.id.action_detalle_to_editar_cita,
                bundleOf("citaId" to cita.id)
            )
        }
    }

    /** La raza se guarda en minúsculas; en el detalle se muestra capitalizada. */
    private fun formatearRaza(raza: String): String =
        raza.replaceFirstChar { letra ->
            if (letra.isLowerCase()) letra.titlecase(Locale.getDefault()) else letra.toString()
        }

    /** Respeta la barra de estado y de navegación (edge-to-edge de Android 15+). */
    private fun aplicarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootDetalle) { root, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            binding.toolbarDetalle.updatePadding(top = bars.top)
            root.updatePadding(
                left = bars.left,
                right = bars.right,
                bottom = bars.bottom
            )
            insets
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
