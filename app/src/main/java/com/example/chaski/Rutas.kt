package com.example.chaski

import kotlinx.serialization.Serializable

@Serializable object Bienvenida
@Serializable object Registro
@Serializable object Inicio
@Serializable object Rutas
@Serializable object Explorar
@Serializable object Comida
@Serializable object MiViaje
@Serializable object Arbol

// ruta con argumentos
@Serializable
data class Resultado(val hechos: List<String>)
