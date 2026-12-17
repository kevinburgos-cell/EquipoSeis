package com.univalle.dogapp.model

/**
 * Respuesta de GET breeds/list/all de dog.ceo.
 * message contiene el nombre de cada raza como clave (las subrazas van en la lista).
 */
data class RazasResponse(val message: Map<String, List<String>>, val status: String)

/**
 * Respuesta de las consultas de imágenes de dog.ceo.
 * message trae la URL de la foto de la mascota.
 */
data class ImagenResponse(val message: String, val status: String)
