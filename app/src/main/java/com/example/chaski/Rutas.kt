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
// data class (no object) porque esta ruta LLEVA DATOS
@Serializable
data class Resultado(val hechos: List<String>)