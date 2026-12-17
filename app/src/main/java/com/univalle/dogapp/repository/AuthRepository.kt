package com.univalle.dogapp.repository

import com.google.firebase.auth.FirebaseAuth
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

/** Recibe FirebaseAuth de Hilt y encapsula las llamadas que usa LoginViewModel. */
class AuthRepository @Inject constructor(private val auth: FirebaseAuth) {
    /**
     * Valida correo y contraseña contra Firebase Authentication.
     * await() espera la respuesta de Firebase sin bloquear el hilo de la interfaz.
     */
    suspend fun iniciarSesion(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    /** Crea una cuenta nueva en Firebase Authentication con el correo y la contraseña. */
    suspend fun registrar(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }
}
