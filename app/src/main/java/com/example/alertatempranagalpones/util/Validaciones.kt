package com.example.alertatempranagalpones.util

/**
 * Reglas de validación de los formularios, en un solo lugar para que el login,
 * el registro y la recuperación usen exactamente las mismas.
 * Cada función devuelve el mensaje de error, o null si el valor es válido.
 */
object Validaciones {

    // Cada parte del dominio va separada por un solo punto (no acepta "galpones..cl")
    private val patronCorreo =
        Regex("^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$")

    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 50 -> "No puede superar los 50 caracteres"
        else -> null
    }

    fun correo(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !patronCorreo.matches(valor.trim()) || valor.contains("..") -> "Ingresa un correo válido"
        else -> null
    }

    fun clave(valor: String): String? = when {
        valor.isBlank() -> "La contraseña es obligatoria"
        valor.length < 6 -> "Debe tener al menos 6 caracteres"
        valor.length > 50 -> "No puede superar los 50 caracteres"
        else -> null
    }

    fun confirmacion(clave: String, confirmar: String): String? = when {
        confirmar.isBlank() -> "Repite la contraseña"
        clave != confirmar -> "Las contraseñas no coinciden"
        else -> null
    }
}
