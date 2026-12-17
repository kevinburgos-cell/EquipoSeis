package com.univalle.dogapp.view.fragment

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentSplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * HU 0.1 - Splash.
 *
 * Destino inicial: anima el ícono y abre Login según el gráfico de navegación.
 * Usa ViewBinding (FragmentSplashBinding) para acceder a iconoSplash.
 */
class SplashFragment : Fragment(R.layout.fragment_splash) {
    // Binding de la vista; se asigna en onViewCreated y se libera en onDestroyView.
    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private var animacion: ObjectAnimator? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Enlaza el layout ya inflado por el Fragment con las propiedades del binding.
        _binding = FragmentSplashBinding.bind(view)

        // Oscila el ícono suavemente mientras dura la espera.
        animacion = ObjectAnimator.ofFloat(binding.iconoSplash, View.ROTATION, -8f, 8f).apply {
            duration = 450
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }

        // La espera se cancela si Android destruye la vista del Splash.
        viewLifecycleOwner.lifecycleScope.launch {
            delay(5_000)
            val navController = findNavController()
            // Solo navega si el Splash sigue siendo el destino visible.
            if (navController.currentDestination?.id == R.id.splashFragment) {
                navController.navigate(R.id.action_splash_to_login)
            }
        }
    }

    override fun onDestroyView() {
        // La animación no debe seguir usando el ImageView cuando se destruye.
        animacion?.cancel()
        animacion = null
        // Se libera el binding para no retener la vista destruida.
        _binding = null
        super.onDestroyView()
    }
}
