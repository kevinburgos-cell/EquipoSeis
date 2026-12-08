package com.univalle.dogapp.view.fragment

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Destino inicial: anima el ícono y abre Login según el gráfico de navegación. */
class SplashFragment : Fragment(R.layout.fragment_splash) {
    private var animacion: ObjectAnimator? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        animacion = ObjectAnimator.ofFloat(view.findViewById(R.id.iconoSplash), View.ROTATION, -8f, 8f).apply {
            duration = 450
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
        // La espera se cancela si Android destruye la vista del Splash.
        viewLifecycleOwner.lifecycleScope.launch {
            delay(5_000)
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.splashFragment) {
                navController.navigate(R.id.action_splash_to_login)
            }
        }
    }

    override fun onDestroyView() {
        // La animación no debe seguir usando el ImageView cuando se destruye.
        animacion?.cancel()
        animacion = null
        super.onDestroyView()
    }
}
