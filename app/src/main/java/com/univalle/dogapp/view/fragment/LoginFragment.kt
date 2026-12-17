package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentLoginBinding
import com.univalle.dogapp.viewmodel.LoginViewModel
import com.univalle.dogapp.viewmodel.LoginViewModel.Estado
import dagger.hilt.android.AndroidEntryPoint

/**
 * HU 1.0 - Login y Registro (Vista).
 *
 * Conecta los controles de fragment_login.xml con LoginViewModel mediante
 * ViewBinding (FragmentLoginBinding) y LiveData; no consulta Firebase directamente.
 */
@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {
    // Hilt entrega el ViewModel con su AuthRepository inyectado.
    private val viewModel: LoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // ViewBinding: enlaza la vista ya inflada con los ids del XML.
        val binding = FragmentLoginBinding.bind(view)

        // Respeta la barra de estado y de navegación (edge-to-edge de Android 15+).
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val zonaSegura = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.updatePadding(zonaSegura.left, zonaSegura.top, zonaSegura.right, zonaSegura.bottom)
            insets
        }

        // Criterio de validación: ambos botones se activan solo con correo,
        // contraseña y sin una petición en curso.
        fun actualizarBotones() {
            val habilitados = !binding.etEmail.text.isNullOrBlank() &&
                !binding.etPassword.text.isNullOrBlank() &&
                viewModel.estado.value != Estado.CARGANDO
            binding.btnLogin.isEnabled = habilitados
            binding.btnRegistro.isEnabled = habilitados
        }

        // Cada cambio en los campos reevalúa si los botones deben estar activos.
        binding.etEmail.doAfterTextChanged { actualizarBotones() }
        binding.etPassword.doAfterTextChanged { actualizarBotones() }
        // Botón Login: pide al ViewModel iniciar sesión con los datos escritos.
        binding.btnLogin.setOnClickListener {
            viewModel.iniciarSesion(binding.etEmail.text.toString(), binding.etPassword.text.toString())
        }
        // Botón Regístrate: crea la cuenta con correo y contraseña.
        binding.btnRegistro.setOnClickListener {
            viewModel.registrar(binding.etEmail.text.toString(), binding.etPassword.text.toString())
        }

        // La vista traduce el estado en navegación o mensajes; no consulta Firebase.
        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            actualizarBotones()
            when (estado) {
                // Login o registro correcto: limpia el evento y entra al Home.
                Estado.EXITO -> {
                    viewModel.consumirResultado()
                    findNavController().navigate(R.id.action_login_to_home)
                }
                // Error de Firebase: elige el mensaje según la acción y limpia el evento.
                Estado.ERROR_LOGIN, Estado.ERROR_REGISTRO -> {
                    val mensaje = if (estado == Estado.ERROR_LOGIN) {
                        R.string.login_incorrecto
                    } else {
                        R.string.error_registro
                    }
                    Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
                    viewModel.consumirResultado()
                }
                // Sin acción: esperando datos o solicitud en curso.
                Estado.LISTO, Estado.CARGANDO -> Unit
            }
        }
    }
}
