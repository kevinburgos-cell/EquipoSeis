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

/** Conecta los controles de fragment_login.xml con el ViewModel de autenticación. */
@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {
    private val viewModel: LoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentLoginBinding.bind(view)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val zonaSegura = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.updatePadding(zonaSegura.left, zonaSegura.top, zonaSegura.right, zonaSegura.bottom)
            insets
        }

        fun actualizarBotones() {
            val habilitados = !binding.etEmail.text.isNullOrBlank() &&
                !binding.etPassword.text.isNullOrBlank() &&
                viewModel.estado.value != Estado.CARGANDO
            binding.btnLogin.isEnabled = habilitados
            binding.btnRegistro.isEnabled = habilitados
        }

        binding.etEmail.doAfterTextChanged { actualizarBotones() }
        binding.etPassword.doAfterTextChanged { actualizarBotones() }
        binding.btnLogin.setOnClickListener {
            viewModel.iniciarSesion(binding.etEmail.text.toString(), binding.etPassword.text.toString())
        }
        binding.btnRegistro.setOnClickListener {
            viewModel.registrar(binding.etEmail.text.toString(), binding.etPassword.text.toString())
        }

        // La vista traduce el estado en navegación o mensajes; no consulta Firebase.
        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            actualizarBotones()
            when (estado) {
                Estado.EXITO -> {
                    viewModel.consumirResultado()
                    findNavController().navigate(R.id.action_login_to_home)
                }
                Estado.ERROR_LOGIN, Estado.ERROR_REGISTRO -> {
                    val mensaje = if (estado == Estado.ERROR_LOGIN) {
                        R.string.login_incorrecto
                    } else {
                        R.string.error_registro
                    }
                    Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
                    viewModel.consumirResultado()
                }
                Estado.LISTO, Estado.CARGANDO -> Unit
            }
        }
    }
}
