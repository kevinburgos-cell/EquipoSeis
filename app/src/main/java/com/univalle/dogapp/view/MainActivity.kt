package com.univalle.dogapp.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.univalle.dogapp.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * Única Activity de la app.
 *
 * @AndroidEntryPoint habilita Hilt para que los Fragments reciban sus ViewModels.
 * El layout activity_main.xml solo contiene un NavHostFragment; la navegación
 * entre pantallas está en res/navigation/nav_graph.xml.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ViewBinding: infla activity_main.xml y coloca el NavHostFragment como contenido.
        setContentView(ActivityMainBinding.inflate(layoutInflater).root)
    }
}
