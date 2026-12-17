package com.example.chaski

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

// todo lo de Firebase en un solo lugar
// Auth guarda correo + contraseña (cifrada, nunca la vemos)
// Firestore guarda el perfil en usuarios/{uid}
object Cuenta {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    // null = nadie inició sesión
    val usuarioActual get() = auth.currentUser

    fun registrar(
        nombre: String,
        apellidos: String,
        correo: String,
        clave: String,
        edad: Int?,
        primeraVisita: Boolean,
        onListo: () -> Unit,
        onError: (String) -> Unit,
    ) {
        auth.createUserWithEmailAndPassword(correo.trim(), clave)
            .addOnSuccessListener { resultado ->
                val uid = resultado.user!!.uid
                // la contraseña NO va aquí, ya la tiene Auth
                val perfil = hashMapOf(
                    "nombre" to nombre.trim(),
                    "apellidos" to apellidos.trim(),
                    "correo" to correo.trim(),
                    "edad" to edad,
                    "primeraVisita" to primeraVisita,
                    "creado" to FieldValue.serverTimestamp(),
                )
                db.collection("usuarios").document(uid).set(perfil)
                    .addOnSuccessListener { onListo() }
                    .addOnFailureListener { e -> onError("Tu cuenta se creó, pero no se guardó tu perfil: ${e.message}") }
            }
            .addOnFailureListener { e -> onError(mensajeDe(e)) }
    }

    fun iniciarSesion(correo: String, clave: String, onListo: () -> Unit, onError: (String) -> Unit) {
        auth.signInWithEmailAndPassword(correo.trim(), clave)
            .addOnSuccessListener { onListo() }
            .addOnFailureListener { e -> onError(mensajeDe(e)) }
    }

    // manda un correo para cambiar la contraseña
    fun recuperarClave(correo: String, onListo: () -> Unit, onError: (String) -> Unit) {
        auth.sendPasswordResetEmail(correo.trim())
            .addOnSuccessListener { onListo() }
            .addOnFailureListener { e -> onError(mensajeDe(e)) }
    }

    fun cerrarSesion() = auth.signOut()

    // lee nombre y apellidos del usuario actual
    fun leerNombre(onListo: (String) -> Unit) {
        val uid = usuarioActual?.uid ?: return
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                val nombre = doc.getString("nombre").orEmpty()
                val apellidos = doc.getString("apellidos").orEmpty()
                onListo("$nombre $apellidos".trim())
            }
    }

    // errores de Firebase en español
    private fun mensajeDe(e: Exception): String = when (e) {
        is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado"
        is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres"
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo"
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
        is FirebaseNetworkException -> "Sin conexión a internet"
        else -> e.message ?: "Algo salió mal, intenta otra vez"
    }
}

// correo con forma de correo
fun correoValido(correo: String) = android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()
